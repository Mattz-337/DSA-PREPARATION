package report;

import billing.Bill;
import billing.BillingService;
import consumer.Consumer;
import consumer.ConsumerNotFoundException;
import consumer.ConsumerRegistry;
import consumer.Meterable;
import storage.CsvStore;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

public final class ReportService {
    private final ConsumerRegistry consumers;
    private final Meterable meter;
    private final BillingService billing;
    private final Path exportDir;

    public ReportService(ConsumerRegistry consumers, Meterable meter,
                         BillingService billing, Path dataDir) {
        this.consumers = consumers;
        this.meter = meter;
        this.billing = billing;
        exportDir = dataDir.resolve("exports");
    }

    public List<Usage> highUsage(YearMonth month, long minimum)
            throws ConsumerNotFoundException {
        if (minimum < 0) {
            throw new IllegalArgumentException("Minimum units cannot be negative.");
        }

        // Break ties by consumer ID so consumers with equal usage are both kept.
        TreeSet<Usage> sorted = new TreeSet<>(Comparator.comparingLong(Usage::units).reversed()
                .thenComparing(usage -> usage.consumer().id()));
        for (Consumer consumer : consumers.all()) {
            meter.usageFor(consumer.id(), month)
                    .ifPresent(units -> sorted.add(new Usage(consumer, units)));
        }
        return sorted.stream().filter(usage -> usage.units() >= minimum).toList();
    }

    public BigDecimal monthlyRevenue(YearMonth month) {
        return billing.all().stream()
                .filter(bill -> bill.isPaid() && YearMonth.from(bill.paidOn()).equals(month))
                .map(Bill::amount)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public DefaulterReport exportDefaulters(LocalDate date) throws IOException {
        List<Bill> defaulters = billing.all().stream()
                .filter(bill -> bill.isOverdueOn(date))
                .sorted(Comparator.comparing(Bill::dueDate).thenComparing(Bill::consumerId))
                .toList();
        Path output = exportDir.resolve("defaulters-" + date + ".csv");
        List<List<String>> rows = defaulters.stream()
                .map(bill -> List.of(bill.consumerId(), bill.month().toString(),
                        bill.dueDate().toString(), bill.amount().toPlainString()))
                .toList();
        CsvStore.write(output, List.of("consumer_id", "month", "due_date", "amount"), rows);
        return new DefaulterReport(defaulters, output);
    }

    public record Usage(Consumer consumer, long units) {}
    public record DefaulterReport(List<Bill> bills, Path file) {}
}
