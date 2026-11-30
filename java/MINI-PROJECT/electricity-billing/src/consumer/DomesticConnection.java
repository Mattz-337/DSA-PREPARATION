package consumer;

import billing.Tariff;
import java.math.BigDecimal;

public final class DomesticConnection extends Connection {
    private static final Tariff<DomesticConnection> TARIFF = new Tariff<>(
            Tariff.Slab.upTo(100, "1.50"), Tariff.Slab.upTo(200, "2.50"),
            Tariff.Slab.upTo(500, "4.00"), Tariff.Slab.unlimited("6.00"));

    public DomesticConnection(String consumerId) {
        super(consumerId);
    }

    @Override
    public ConnectionType type() {
        return ConnectionType.DOMESTIC;
    }

    @Override
    public BigDecimal fixedCharge() {
        return new BigDecimal("50.00");
    }

    @Override
    public BigDecimal calculateCharge(long units) {
        return TARIFF.calculate(this, units);
    }
}
