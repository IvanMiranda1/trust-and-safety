package trustAndSafety.infrastructure.didit.security;

public interface DiditWebhookSignatureVerifier {

    void verify(
            String rawBody,
            String timestamp,
            String signature);
            
}