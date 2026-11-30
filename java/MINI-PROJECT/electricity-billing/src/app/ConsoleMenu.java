package app;

import billing.Bill;
import billing.BillingService;
import consumer.ConnectionType;
import consumer.Consumer;
import consumer.ConsumerNotFoundException;
import consumer.ConsumerRegistry;
import consumer.InvalidReadingException;
import consumer.MeterService;
import report.ReportService;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.OptionalLong;

final class ConsoleMenu {
    private final ConsumerRegistry consumers;
    private final MeterService meter;
    private final BillingService billing;
    private final ReportService reports;
    private final BufferedReader input = new BufferedReader(new InputStreamReader(System.in));

    ConsoleMenu(ConsumerRegistry consumers, MeterService meter,
                BillingService billing, ReportService reports) {
        this.consumers = consumers;
        this.meter = meter;
        this.billing = billing;
        this.reports = reports;
    }

    void run() throws IOException {
        while (true) {
            System.out.print("""

                    Electricity Billing and Usage Analytics
                    1. Register consumer and connection
                    2. List consumers
                    3. Enter meter reading
                    4. Import meter readings from CSV
                    5. Generate monthly bill
                    6. Record full payment
                    7. Show usage and monthly revenue
                    8. Export defaulter report
                    9. List and export monthly bills
                    0. Exit
                    """);
            try {
                String choice = prompt("Choice: ");
                if (choice.equals("0")) {
                    System.out.println("Goodbye.");
                    return;
                }
                execute(choice);
            } catch (EOFException ex) {
                System.out.println();
                return;
            } catch (ConsumerNotFoundException | InvalidReadingException |
                     DateTimeException | IllegalArgumentException | IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void execute(String choice)
            throws IOException, ConsumerNotFoundException, InvalidReadingException {
        switch (choice) {
            case "1" -> register();
            case "2" -> listConsumers();
            case "3" -> recordReading();
            case "4" -> importReadings();
            case "5" -> generateBill();
            case "6" -> recordPayment();
            case "7" -> showUsage();
            case "8" -> exportDefaulters();
            case "9" -> exportBills();
            default -> System.out.println("Choose an option from 0 through 9.");
        }
    }

    private void register() throws IOException {
        String id = prompt("Consumer ID: ");
        String name = prompt("Consumer name: ");
        ConnectionType type = ConnectionType.parse(prompt("Type (DOMESTIC/COMMERCIAL/INDUSTRIAL): "));
        Consumer consumer = consumers.register(id, name, type);
        System.out.println("Registered " + consumer.id() + " — " + consumer.name() + " (" + type + ").");
    }

    private void listConsumers() {
        List<Consumer> records = consumers.all();
        if (records.isEmpty()) {
            System.out.println("No consumers registered.");
        }
        records.forEach(consumer -> System.out.printf("%s | %s | %s%n",
                consumer.id(), consumer.name(), consumer.connection().type()));
    }

    private void recordReading() throws IOException, ConsumerNotFoundException, InvalidReadingException {
        String id = prompt("Consumer ID: ");
        LocalDate date = LocalDate.parse(prompt("Reading date (YYYY-MM-DD): "));
        long value = wholeNumber(prompt("Cumulative meter value: "), "Meter value");
        OptionalLong delta = meter.recordReading(id, date, value);
        if (delta.isPresent()) {
            System.out.println("Reading saved. Interval usage: " + delta.getAsLong() + " units.");
        } else {
            System.out.println("Baseline reading saved.");
        }
    }

    private void importReadings() throws IOException {
        Path file = Path.of(prompt("Input CSV path: "));
        System.out.println("Imported " + meter.importCsv(file) + " readings.");
    }

    private void generateBill() throws IOException, ConsumerNotFoundException {
        String id = prompt("Consumer ID: ");
        YearMonth month = readMonth();
        LocalDate date = readDate("Issue date");
        printBill(billing.generate(id, month, date, meter));
    }

    private void recordPayment() throws IOException, ConsumerNotFoundException {
        String id = prompt("Consumer ID: ");
        YearMonth month = readMonth();
        LocalDate date = readDate("Payment date");
        BillingService.Payment payment = billing.recordPayment(id, month, date);
        if (!payment.overdueNotice().isEmpty()) {
            System.out.println("Late payment: " + payment.overdueNotice());
        }
        System.out.println("Payment recorded.");
        printBill(payment.bill());
    }

    private void showUsage() throws IOException, ConsumerNotFoundException {
        YearMonth month = readMonth();
        long minimum = wholeNumber(prompt("High-usage threshold in units: "), "Threshold");
        List<ReportService.Usage> usage = reports.highUsage(month, minimum);
        System.out.println("High-usage consumers for " + month + ":");
        if (usage.isEmpty()) {
            System.out.println("No consumers reached the threshold.");
        }
        usage.forEach(entry -> System.out.printf("%s | %s | %d units%n",
                entry.consumer().id(), entry.consumer().name(), entry.units()));
        System.out.println("Total payments received in " + month + ": "
                + reports.monthlyRevenue(month).toPlainString());
    }

    private void exportDefaulters() throws IOException {
        LocalDate date = readDate("Report date");
        ReportService.DefaulterReport report = reports.exportDefaulters(date);
        System.out.println("Defaulters as of " + date + ": " + report.bills().size());
        report.bills().forEach(bill -> printBill(bill, "UNPAID as of " + date));
        System.out.println("Saved to " + report.file());
    }

    private void exportBills() throws IOException {
        YearMonth month = readMonth();
        List<Bill> monthly = billing.all().stream().filter(bill -> bill.month().equals(month)).toList();
        System.out.println("Bills for " + month + ": " + monthly.size());
        monthly.forEach(ConsoleMenu::printBill);
        System.out.println("Saved to " + billing.exportMonth(month));
    }

    private static void printBill(Bill bill) {
        String status = bill.isPaid() ? "PAID on " + bill.paidOn() : "UNPAID";
        printBill(bill, status);
    }

    private static void printBill(Bill bill, String status) {
        System.out.printf("%s | %s | %d units | Amount %s | Issued %s | Due %s | %s%n",
                bill.consumerId(), bill.month(), bill.units(), bill.amount().toPlainString(),
                bill.issueDate(), bill.dueDate(), status);
    }

    private YearMonth readMonth() throws IOException {
        return YearMonth.parse(prompt("Month (YYYY-MM): "));
    }

    private LocalDate readDate(String label) throws IOException {
        String value = prompt(label + " (YYYY-MM-DD, Enter for today): ");
        return value.isEmpty() ? LocalDate.now() : LocalDate.parse(value);
    }

    private static long wholeNumber(String value, String label) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    private String prompt(String message) throws IOException {
        System.out.print(message);
        System.out.flush();
        String value = input.readLine();
        if (value == null) {
            throw new EOFException();
        }
        return value.strip();
    }
}
