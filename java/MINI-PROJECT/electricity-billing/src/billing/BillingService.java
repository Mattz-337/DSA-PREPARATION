package billing;

import consumer.Consumer;
import consumer.ConsumerNotFoundException;
import consumer.ConsumerRegistry;
import consumer.Meterable;
import storage.CsvStore;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class BillingService {
    private static final List<String> HEADER = List.of("consumer_id", "month", "units",
            "amount", "issue_date", "due_date", "paid_on");
    private static final int DAYS_TO_PAY = 15;

    private final ConsumerRegistry consumers;
    private final Path dataDir;
    private final Path file;
    private ArrayList<Bill> bills = new ArrayList<>();

    public BillingService(ConsumerRegistry consumers, Path dataDir) throws IOException {
        this.consumers = consumers;
        this.dataDir = dataDir;
        file = dataDir.resolve("bills.csv");
        if (CsvStore.exists(file)) {
            load();
        }
    }

    public Bill generate(String id, YearMonth month, LocalDate issueDate, Meterable meter)
            throws ConsumerNotFoundException, IOException {
        Consumer consumer = consumers.require(id);
        if (hasBill(consumer.id(), month)) {
            throw new IllegalArgumentException("A bill already exists for " + consumer.id() + " in " + month + ".");
        }
        long units = meter.usageFor(consumer.id(), month).orElseThrow(
                () -> new IllegalArgumentException("No billable reading interval for " + month + "."));
        BigDecimal amount = consumer.connection().calculateCharge(units);
        Bill bill = new Bill(consumer.id(), month, units, amount, issueDate,
                issueDate.plusDays(DAYS_TO_PAY), null);
        ArrayList<Bill> pending = new ArrayList<>(bills);
        pending.add(bill);
        save(pending);
        return bill;
    }

    public Payment recordPayment(String id, YearMonth month, LocalDate date)
            throws ConsumerNotFoundException, IOException {
        String consumerId = consumers.require(id).id();
        int index = indexOf(consumerId, month);
        if (index < 0) {
            throw new IllegalArgumentException("No bill found for " + consumerId + " in " + month + ".");
        }
        Bill original = bills.get(index);
        Bill paid = original.paidOnDate(date);
        String notice = "";
        try {
            original.checkPaymentDue(date);
        } catch (PaymentOverdueException ex) {
            notice = ex.getMessage();
        }

        ArrayList<Bill> pending = new ArrayList<>(bills);
        pending.set(index, paid);
        save(pending);
        return new Payment(paid, notice);
    }

    public boolean hasBill(String id, YearMonth month) {
        return indexOf(id, month) >= 0;
    }

    public List<Bill> all() {
        return List.copyOf(bills);
    }

    public Path exportMonth(YearMonth month) throws IOException {
        Path output = dataDir.resolve("exports").resolve("bills-" + month + ".csv");
        List<List<String>> rows = bills.stream()
                .filter(bill -> bill.month().equals(month))
                .map(BillingService::toRow)
                .toList();
        CsvStore.write(output, HEADER, rows);
        return output;
    }

    private int indexOf(String id, YearMonth month) {
        for (int i = 0; i < bills.size(); i++) {
            Bill bill = bills.get(i);
            if (bill.consumerId().equals(id) && bill.month().equals(month)) {
                return i;
            }
        }
        return -1;
    }

    private void save(ArrayList<Bill> pending) throws IOException {
        CsvStore.write(file, HEADER, pending.stream().map(BillingService::toRow).toList());
        bills = pending;
    }

    private void load() throws IOException {
        for (CsvStore.Row row : CsvStore.read(file, HEADER)) {
            try {
                String id = consumers.require(row.value(0)).id();
                YearMonth month = YearMonth.parse(row.value(1));
                LocalDate paidOn = row.value(6).isEmpty() ? null : LocalDate.parse(row.value(6));
                Bill bill = new Bill(id, month, Long.parseLong(row.value(2)),
                        new BigDecimal(row.value(3)), LocalDate.parse(row.value(4)),
                        LocalDate.parse(row.value(5)), paidOn);
                if (hasBill(id, month)) {
                    throw new IllegalArgumentException("Duplicate bill for " + id + " in " + month + ".");
                }
                bills.add(bill);
            } catch (ConsumerNotFoundException | IllegalArgumentException | DateTimeException ex) {
                throw row.invalid(ex);
            }
        }
    }

    private static List<String> toRow(Bill bill) {
        return List.of(bill.consumerId(), bill.month().toString(), Long.toString(bill.units()),
                bill.amount().toPlainString(), bill.issueDate().toString(), bill.dueDate().toString(),
                bill.isPaid() ? bill.paidOn().toString() : "");
    }

    public record Payment(Bill bill, String overdueNotice) {}
}
