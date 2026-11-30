package storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public final class CsvStore {
    private CsvStore() {}

    public record Row(Path file, int line, List<String> fields) {
        public String value(int index) {
            return fields.get(index);
        }

        public IOException invalid(Exception cause) {
            return new IOException(file + " (line " + line + "): " + cause.getMessage(), cause);
        }
    }

    public static boolean exists(Path file) {
        return !Files.notExists(file);
    }

    public static List<Row> read(Path file, List<String> expectedHeader) throws IOException {
        List<Row> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String first = reader.readLine();
            if (first != null && first.startsWith("\uFEFF")) {
                first = first.substring(1);
            }
            if (first == null || !parse(new Row(file, 1, List.of()), first).equals(expectedHeader)) {
                throw new IOException(file + ": expected header " + String.join(",", expectedHeader));
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                Row location = new Row(file, lineNumber, List.of());
                List<String> fields = parse(location, line);
                if (fields.size() != expectedHeader.size()) {
                    throw location.invalid(new IllegalArgumentException(
                            "Expected " + expectedHeader.size() + " CSV columns."));
                }
                rows.add(new Row(file, lineNumber, fields));
            }
        }
        return rows;
    }

    public static void write(Path file, List<String> header, List<List<String>> rows)
            throws IOException {
        Path destination = file.toAbsolutePath().normalize();
        Path parent = destination.getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, ".billing-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writeRow(writer, header);
                for (List<String> row : rows) {
                    if (row.size() != header.size()) {
                        throw new IllegalArgumentException("CSV row and header sizes must match.");
                    }
                    writeRow(writer, row);
                }
            }
            Files.move(temporary, destination, ATOMIC_MOVE, REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void writeRow(BufferedWriter writer, List<String> fields) throws IOException {
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                writer.write(',');
            }

            String field = fields.get(i);
            if (field.contains("\n") || field.contains("\r")) {
                throw new IllegalArgumentException("CSV fields must fit on one line.");
            }
            if (field.contains(",") || field.contains("\"") || !field.equals(field.strip())) {
                writer.write('"');
                writer.write(field.replace("\"", "\"\""));
                writer.write('"');
            } else {
                writer.write(field);
            }
        }
        writer.newLine();
    }

    private static List<String> parse(Row location, String line) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean closedQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (inQuotes) {
                if (character != '"') {
                    field.append(character);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = false;
                    closedQuotes = true;
                }
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                closedQuotes = false;
            } else if (character == '"' && field.length() == 0 && !closedQuotes) {
                inQuotes = true;
            } else if (character == '"' || closedQuotes) {
                throw location.invalid(new IllegalArgumentException("Malformed quoted CSV field."));
            } else {
                field.append(character);
            }
        }
        if (inQuotes) {
            throw location.invalid(new IllegalArgumentException("Unclosed quoted CSV field."));
        }
        fields.add(field.toString());
        return List.copyOf(fields);
    }
}
