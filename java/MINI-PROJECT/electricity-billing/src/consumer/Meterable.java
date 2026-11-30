package consumer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.OptionalLong;

public interface Meterable {
    OptionalLong recordReading(String id, LocalDate date, long meterValue)
            throws ConsumerNotFoundException, InvalidReadingException, IOException;

    OptionalLong usageFor(String id, YearMonth month) throws ConsumerNotFoundException;
}
