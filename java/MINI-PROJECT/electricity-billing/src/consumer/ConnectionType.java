package consumer;

import java.util.Locale;

public enum ConnectionType {
    DOMESTIC, COMMERCIAL, INDUSTRIAL;

    public static ConnectionType parse(String text) {
        try {
            return valueOf(text.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Choose DOMESTIC, COMMERCIAL, or INDUSTRIAL.");
        }
    }

    public Connection create(String consumerId) {
        return switch (this) {
            case DOMESTIC -> new DomesticConnection(consumerId);
            case COMMERCIAL -> new CommercialConnection(consumerId);
            case INDUSTRIAL -> new IndustrialConnection(consumerId);
        };
    }
}
