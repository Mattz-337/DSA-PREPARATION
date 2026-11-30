package billing;

import consumer.Connection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public final class Tariff<T extends Connection> {
    public record Slab(long upperLimit, BigDecimal rate) {
        public Slab {
            Objects.requireNonNull(rate, "rate");
            if (upperLimit <= 0 || rate.signum() < 0) {
                throw new IllegalArgumentException("Invalid tariff slab.");
            }
        }

        public static Slab upTo(long upperLimit, String rate) {
            return new Slab(upperLimit, new BigDecimal(rate));
        }

        public static Slab unlimited(String rate) {
            return upTo(Long.MAX_VALUE, rate);
        }
    }

    private final List<Slab> slabs;

    public Tariff(Slab... slabs) {
        this.slabs = List.of(slabs);
        long previousLimit = 0;
        for (Slab slab : this.slabs) {
            if (slab.upperLimit() <= previousLimit) {
                throw new IllegalArgumentException("Slab limits must increase.");
            }
            previousLimit = slab.upperLimit();
        }
        if (previousLimit != Long.MAX_VALUE) {
            throw new IllegalArgumentException("The final slab must be unlimited.");
        }
    }

    public BigDecimal calculate(T connection, long units) {
        if (units < 0) {
            throw new IllegalArgumentException("Billed units cannot be negative.");
        }

        BigDecimal total = connection.fixedCharge();
        long unitsCharged = 0;
        for (Slab slab : slabs) {
            long unitsInSlab = Math.min(units, slab.upperLimit()) - unitsCharged;
            total = total.add(slab.rate().multiply(BigDecimal.valueOf(unitsInSlab)));
            unitsCharged += unitsInSlab;
            if (unitsCharged == units) {
                break;
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
