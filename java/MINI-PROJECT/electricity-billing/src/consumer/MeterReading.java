package consumer;

import java.time.LocalDate;
import java.util.Objects;

public record MeterReading(String consumerId, LocalDate date, long meterValue) {
    public MeterReading {
        consumerId = Consumer.required(consumerId, "Consumer ID");
        Objects.requireNonNull(date, "date");
        if (meterValue < 0) {
            throw new IllegalArgumentException("Meter value cannot be negative.");
        }
    }

    public long unitsSince(MeterReading previous) throws InvalidReadingException {
        if (!consumerId.equals(previous.consumerId())) {
            throw new InvalidReadingException("Meter readings belong to different consumers.");
        }
        if (!date.isAfter(previous.date())) {
            throw new InvalidReadingException("Reading date must be later than the previous reading.");
        }
        if (meterValue < previous.meterValue()) {
            throw new InvalidReadingException("Meter value cannot be less than the previous reading.");
        }
        return meterValue - previous.meterValue();
    }
}
