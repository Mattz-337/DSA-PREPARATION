package billing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;

public record Bill(String consumerId, YearMonth month, long units, BigDecimal amount,
                   LocalDate issueDate, LocalDate dueDate, LocalDate paidOn) implements Payable {
    public Bill {
        Objects.requireNonNull(consumerId, "consumer ID");
        Objects.requireNonNull(month, "month");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(issueDate, "issue date");
        Objects.requireNonNull(dueDate, "due date");
        if (units < 0 || amount.signum() < 0) {
            throw new IllegalArgumentException("Billed units and amount must be non-negative.");
        }
        if (issueDate.isBefore(month.atEndOfMonth())) {
            throw new IllegalArgumentException("Issue date must be on or after the last day of the billing month.");
        }
        if (dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be before issue date.");
        }
        if (paidOn != null && paidOn.isBefore(issueDate)) {
            throw new IllegalArgumentException("Payment date cannot be before issue date.");
        }
    }

    @Override
    public boolean isPaid() {
        return paidOn != null;
    }

    public boolean isOverdueOn(LocalDate date) {
        return date.isAfter(dueDate) && (paidOn == null || paidOn.isAfter(date));
    }

    @Override
    public void checkPaymentDue(LocalDate date) throws PaymentOverdueException {
        if (isOverdueOn(date)) {
            throw new PaymentOverdueException(dueDate);
        }
    }

    @Override
    public Bill paidOnDate(LocalDate date) {
        Objects.requireNonNull(date, "payment date");
        if (isPaid()) {
            throw new IllegalArgumentException("This bill was already paid on " + paidOn + ".");
        }
        return new Bill(consumerId, month, units, amount, issueDate, dueDate, date);
    }
}
