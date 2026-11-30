package consumer;

import billing.Tariff;
import java.math.BigDecimal;

public final class IndustrialConnection extends Connection {
    private static final Tariff<IndustrialConnection> TARIFF = new Tariff<>(
            Tariff.Slab.upTo(500, "4.00"), Tariff.Slab.upTo(1000, "6.00"),
            Tariff.Slab.unlimited("8.00"));

    public IndustrialConnection(String consumerId) {
        super(consumerId);
    }

    @Override
    public ConnectionType type() {
        return ConnectionType.INDUSTRIAL;
    }

    @Override
    public BigDecimal fixedCharge() {
        return new BigDecimal("500.00");
    }

    @Override
    public BigDecimal calculateCharge(long units) {
        return TARIFF.calculate(this, units);
    }
}
