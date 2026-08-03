package trustAndSafety.infrastructure.didit.exception;

public class InvalidWebhookSignatureException
        extends RuntimeException {

    public InvalidWebhookSignatureException(String message) {
        super(message);
    }
}
