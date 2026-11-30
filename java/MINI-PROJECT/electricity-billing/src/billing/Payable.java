package billing;

import java.time.LocalDate;

public interface Payable {
    boolean isPaid();

    Payable paidOnDate(LocalDate date);

    void checkPaymentDue(LocalDate date) throws PaymentOverdueException;
}
