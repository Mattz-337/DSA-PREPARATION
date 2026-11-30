package consumer;

import storage.CsvStore;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.BiPredicate;

public final class MeterService implements Meterable {
    private static final List<String> HEADER = List.of("consumer_id", "date", "meter_value");

    private final ConsumerRegistry consumers;
    private final Path file;
    private final BiPredicate<String, YearMonth> billed;
    private Map<String, List<MeterReading>> readings = new HashMap<>();

    public MeterService(ConsumerRegistry consumers, Path dataDir,
                        BiPredicate<String, YearMonth> billed) throws IOException {
        this.consumers = consumers;
        this.file = dataDir.resolve("readings.csv");
        this.billed = billed;
        if (CsvStore.exists(file)) {
            for (ImportRow row : readRows(file)) {
                try {
                    append(readings, row.reading());
                } catch (InvalidReadingException ex) {
                    throw row.source().invalid(ex);
                }
            }
        }
    }

    @Override
    public OptionalLong recordReading(String id, LocalDate date, long value)
            throws ConsumerNotFoundException, InvalidReadingException, IOException {
        if (value < 0) {
            throw new InvalidReadingException("Meter value cannot be negative.");
        }
        MeterReading reading = new MeterReading(consumers.require(id).id(), date, value);
        Map<String, List<MeterReading>> pending = new HashMap<>(readings);
        OptionalLong delta = stage(pending, reading);
        save(pending);
        return delta;
    }

    public int importCsv(Path source) throws IOException {
        List<ImportRow> rows = readRows(source);
        Map<String, List<MeterReading>> pending = new HashMap<>(readings);
        for (ImportRow row : rows) {
            try {
                stage(pending, row.reading());
            } catch (InvalidReadingException ex) {
                throw row.source().invalid(ex);
            }
        }
        if (!rows.isEmpty()) {
            save(pending);
        }
        return rows.size();
    }

    @Override
    public OptionalLong usageFor(String id, YearMonth month) throws ConsumerNotFoundException {
        List<MeterReading> history = readings.getOrDefault(consumers.require(id).id(), List.of());
        long units = 0;
        boolean hasUsage = false;
        for (int i = 1; i < history.size(); i++) {
            MeterReading current = history.get(i);
            if (YearMonth.from(current.date()).equals(month)) {
                units += current.meterValue() - history.get(i - 1).meterValue();
                hasUsage = true;
            }
        }
        return hasUsage ? OptionalLong.of(units) : OptionalLong.empty();
    }

    private OptionalLong stage(Map<String, List<MeterReading>> pending, MeterReading reading)
            throws InvalidReadingException {
        YearMonth month = YearMonth.from(reading.date());
        if (billed.test(reading.consumerId(), month)) {
            throw new InvalidReadingException("A bill already exists for " + month + ".");
        }
        return append(pending, reading);
    }

    private static OptionalLong append(Map<String, List<MeterReading>> target, MeterReading reading)
            throws InvalidReadingException {
        List<MeterReading> history = target.getOrDefault(reading.consumerId(), List.of());
        OptionalLong delta = history.isEmpty() ? OptionalLong.empty()
                : OptionalLong.of(reading.unitsSince(history.get(history.size() - 1)));
        List<MeterReading> updated = new ArrayList<>(history);
        updated.add(reading);
        target.put(reading.consumerId(), updated);
        return delta;
    }

    private void save(Map<String, List<MeterReading>> pending) throws IOException {
        List<List<String>> rows = pending.values().stream()
                .flatMap(List::stream)
                .sorted(Comparator.comparing(MeterReading::consumerId).thenComparing(MeterReading::date))
                .map(reading -> List.of(reading.consumerId(), reading.date().toString(),
                        Long.toString(reading.meterValue())))
                .toList();
        CsvStore.write(file, HEADER, rows);
        readings = pending;
    }

    private List<ImportRow> readRows(Path source) throws IOException {
        List<ImportRow> rows = new ArrayList<>();
        for (CsvStore.Row row : CsvStore.read(source, HEADER)) {
            try {
                String id = consumers.require(row.value(0)).id();
                MeterReading reading = new MeterReading(id, LocalDate.parse(row.value(1).strip()),
                        Long.parseLong(row.value(2).strip()));
                rows.add(new ImportRow(row, reading));
            } catch (IllegalArgumentException | DateTimeException |
                     ConsumerNotFoundException ex) {
                throw row.invalid(ex);
            }
        }
        rows.sort(Comparator.comparing((ImportRow row) -> row.reading().consumerId())
                .thenComparing(row -> row.reading().date()));
        return rows;
    }

    private record ImportRow(CsvStore.Row source, MeterReading reading) {}
}
