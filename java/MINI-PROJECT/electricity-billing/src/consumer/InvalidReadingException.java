package consumer;

public final class InvalidReadingException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidReadingException(String message) {
        super(message);
    }
}
