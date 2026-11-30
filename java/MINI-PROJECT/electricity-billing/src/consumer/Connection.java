package consumer;

import java.math.BigDecimal;

public abstract class Connection {
    private final String consumerId;

    protected Connection(String consumerId) {
        this.consumerId = Consumer.required(consumerId, "Consumer ID");
    }

    public final String consumerId() {
        return consumerId;
    }

    public abstract ConnectionType type();
    public abstract BigDecimal fixedCharge();
    public abstract BigDecimal calculateCharge(long units);
}
