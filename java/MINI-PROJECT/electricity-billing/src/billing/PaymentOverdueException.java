package billing;

import java.time.LocalDate;

public final class PaymentOverdueException extends Exception {
    private static final long serialVersionUID = 1L;

    public PaymentOverdueException(LocalDate dueDate) {
        super("Payment was due on " + dueDate + ".");
    }
}
