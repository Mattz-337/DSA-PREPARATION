package consumer;

public final class ConsumerNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public ConsumerNotFoundException(String id) {
        super("No consumer found with ID " + id + ".");
    }
}
