package trustAndSafety.infrastructure.didit.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;

import shared.infrastructure.adapter.FakeClock;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.exception.InvalidWebhookSignatureException;

class DiditWebhookSignatureVerifierTest {

    private static final String WEBHOOK_SECRET = "test-secret";

    @Test
    void shouldAcceptValidWebhookSignature() throws Exception {

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-07-13T15:00:00Z"));

        DiditWebhookSignatureVerifier verifier =
                new HmacDiditWebhookSignatureVerifier(
                        properties(),//auxiliar method
                        clock);

        String rawBody = """
                {
                    "event_id": "event-1",
                    "status": "Approved"
                }
                """;

        String timestamp =
                String.valueOf(clock.now().getEpochSecond());

        String signature =
                createSignature(rawBody);

        assertDoesNotThrow(
                () -> verifier.verify(
                        rawBody,
                        timestamp,
                        signature));
    }

    @Test
    void shouldRejectInvalidWebhookSignature() {

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-07-13T15:00:00Z"));

        DiditWebhookSignatureVerifier verifier =
                new HmacDiditWebhookSignatureVerifier(
                        properties(),
                        clock);

        String rawBody = """
                {
                    "event_id": "event-1"
                }
                """;

        String timestamp =
                String.valueOf(clock.now().getEpochSecond());

        assertThrows(
                InvalidWebhookSignatureException.class,
                () -> verifier.verify(
                        rawBody,
                        timestamp,
                        "invalid-signature"));
    }

    @Test
    void shouldRejectExpiredWebhookTimestamp() {

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-07-13T15:10:00Z"));

        DiditWebhookSignatureVerifier verifier =
                new HmacDiditWebhookSignatureVerifier(
                        properties(),
                        clock);

        String expiredTimestamp =
                String.valueOf(
                        Instant.parse("2026-07-13T15:00:00Z")
                                .getEpochSecond());

        assertThrows(
                InvalidWebhookSignatureException.class,
                () -> verifier.verify(
                        "{}",
                        expiredTimestamp,
                        "irrelevant-signature"));
    }

    private DiditProperties properties() {

        return new DiditProperties(
                "api-key",
                "workflow-id",
                "https://verification.didit.me",
                "https://example.com/callback",
                WEBHOOK_SECRET);
    }

    private String createSignature(
            String rawBody) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec key =
                new SecretKeySpec(
                        WEBHOOK_SECRET.getBytes(
                                StandardCharsets.UTF_8),
                        "HmacSHA256");

        mac.init(key);

        byte[] hash =
                mac.doFinal(
                        rawBody.getBytes(
                                StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hash);
    }

    
}
