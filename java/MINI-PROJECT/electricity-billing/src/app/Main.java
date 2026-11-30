package app;

import billing.BillingService;
import consumer.ConsumerRegistry;
import consumer.MeterService;
import report.ReportService;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Usage: java -cp out app.Main [data-directory]");
            System.exit(2);
        }

        try {
            Path dataDir = Path.of(args.length == 0 ? "data" : args[0])
                    .toAbsolutePath().normalize();
            Files.createDirectories(dataDir);
            try (FileChannel channel = FileChannel.open(dataDir.resolve(".lock"), CREATE, WRITE);
                 FileLock lock = channel.tryLock()) {
                if (lock == null) {
                    throw new IOException("Another session is using this data directory: " + dataDir);
                }

                ConsumerRegistry consumers = new ConsumerRegistry(dataDir);
                BillingService billing = new BillingService(consumers, dataDir);
                MeterService meter = new MeterService(consumers, dataDir, billing::hasBill);
                ReportService reports = new ReportService(consumers, meter, billing, dataDir);
                System.out.println("Data directory: " + dataDir);
                new ConsoleMenu(consumers, meter, billing, reports).run();
            }
        } catch (IOException | InvalidPathException ex) {
            System.err.println("Application error: " + ex.getMessage());
            System.exit(1);
        }
    }
}
