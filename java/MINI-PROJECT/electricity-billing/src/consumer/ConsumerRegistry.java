package consumer;

import storage.CsvStore;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConsumerRegistry {
    private static final List<String> HEADER = List.of("consumer_id", "name", "connection_type");

    private final Path file;
    private final Map<String, Consumer> consumers = new LinkedHashMap<>();

    public ConsumerRegistry(Path dataDir) throws IOException {
        file = dataDir.resolve("consumers.csv");
        if (CsvStore.exists(file)) {
            load();
        }
    }

    public Consumer register(String id, String name, ConnectionType type) throws IOException {
        Connection connection = type.create(id);
        Consumer consumer = new Consumer(connection.consumerId(), name, connection);
        if (consumers.containsKey(consumer.id())) {
            throw new IllegalArgumentException("Consumer ID already exists: " + consumer.id() + ".");
        }

        List<List<String>> rows = new ArrayList<>();
        consumers.values().forEach(existing -> rows.add(toRow(existing)));
        rows.add(toRow(consumer));
        CsvStore.write(file, HEADER, rows);
        consumers.put(consumer.id(), consumer);
        return consumer;
    }

    public Consumer require(String id) throws ConsumerNotFoundException {
        String normalized = id.strip();
        Consumer consumer = consumers.get(normalized);
        if (consumer == null) {
            throw new ConsumerNotFoundException(normalized);
        }
        return consumer;
    }

    public List<Consumer> all() {
        return List.copyOf(consumers.values());
    }

    private void load() throws IOException {
        for (CsvStore.Row row : CsvStore.read(file, HEADER)) {
            try {
                Connection connection = ConnectionType.parse(row.value(2)).create(row.value(0));
                Consumer consumer = new Consumer(connection.consumerId(), row.value(1), connection);
                if (consumers.putIfAbsent(consumer.id(), consumer) != null) {
                    throw new IllegalArgumentException("Duplicate consumer ID " + consumer.id());
                }
            } catch (IllegalArgumentException ex) {
                throw row.invalid(ex);
            }
        }
    }

    private static List<String> toRow(Consumer consumer) {
        return List.of(consumer.id(), consumer.name(), consumer.connection().type().name());
    }
}
