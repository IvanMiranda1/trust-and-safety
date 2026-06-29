package trustAndSafety.infrastructure.didit;

public class DiditApiException extends RuntimeException {

    public DiditApiException(String message) {
        super(message);
    }

    public DiditApiException(String message, Throwable cause) {
        super(message, cause);
    }
}