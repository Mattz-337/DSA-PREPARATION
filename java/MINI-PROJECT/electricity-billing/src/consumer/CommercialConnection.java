package consumer;

import billing.Tariff;
import java.math.BigDecimal;

public final class CommercialConnection extends Connection {
    private static final Tariff<CommercialConnection> TARIFF = new Tariff<>(
            Tariff.Slab.upTo(100, "3.00"), Tariff.Slab.upTo(500, "5.00"),
            Tariff.Slab.unlimited("7.00"));

    public CommercialConnection(String consumerId) {
        super(consumerId);
    }

    @Override
    public ConnectionType type() {
        return ConnectionType.COMMERCIAL;
    }

    @Override
    public BigDecimal fixedCharge() {
        return new BigDecimal("150.00");
    }

    @Override
    public BigDecimal calculateCharge(long units) {
        return TARIFF.calculate(this, units);
    }
}
