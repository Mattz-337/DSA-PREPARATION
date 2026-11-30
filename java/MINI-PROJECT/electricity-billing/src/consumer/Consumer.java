package consumer;

import java.util.Objects;

public record Consumer(String id, String name, Connection connection) {
    public Consumer {
        id = required(id, "Consumer ID");
        name = required(name, "Consumer name");
        Objects.requireNonNull(connection, "connection");
        if (!id.equals(connection.consumerId())) {
            throw new IllegalArgumentException("Connection belongs to a different consumer.");
        }
    }

    static String required(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        if (text.contains("\n") || text.contains("\r")) {
            throw new IllegalArgumentException(field + " must fit on one line.");
        }
        return text.strip();
    }
}
