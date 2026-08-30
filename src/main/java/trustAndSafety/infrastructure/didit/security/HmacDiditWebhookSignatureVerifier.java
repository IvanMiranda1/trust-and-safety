package trustAndSafety.infrastructure.didit.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import shared.domain.ports.Clock;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.exception.InvalidWebhookSignatureException;

public final class HmacDiditWebhookSignatureVerifier
        implements DiditWebhookSignatureVerifier {

    private static final long MAX_TIMESTAMP_AGE_SECONDS = 300;

    private final DiditProperties properties;
    private final Clock clock;

    public HmacDiditWebhookSignatureVerifier(
            DiditProperties properties,
            Clock clock) {

        this.properties = Objects.requireNonNull(properties);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void verify(
            String rawBody,
            String timestamp,
            String signature) {

        // timestamp
        long receivedTimestamp;
        try {
            receivedTimestamp = Long.parseLong(timestamp);

            // validar...
        } catch (NumberFormatException e) {
            throw new InvalidWebhookSignatureException(
                    "Invalid webhook timestamp");
        }
        
        long now = clock.now().getEpochSecond();

        if (Math.abs(now - receivedTimestamp) > MAX_TIMESTAMP_AGE_SECONDS) {
            throw new InvalidWebhookSignatureException(
                    "Expired webhook timestamp");
        }
        // HMAC
        try {

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    properties.webhookSecret()
                            .getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");

            mac.init(key);

            byte[] hash = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));

            // parse to hexadecimal
            String expectedSignature = HexFormat.of().formatHex(hash);

            // Comparacion segura
            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8))) {

                throw new InvalidWebhookSignatureException(
                        "Invalid webhook signature");
            }

        } catch (GeneralSecurityException e) {

            throw new RuntimeException(e);
        }

    }
}

/**
 * ✔️ Timestamp
 * Se calcula el timestamp
 * si lo recibe 50seg mas tarde luego de ser enviado por didit ACEPTADO
 * si tarda 20min RECHAZADO. Pudo haber sido capturado y reenviado por otra
 * persona.
 * 
 * ✔️ HMAC
 * 
 * HMAC(
 * body,
 * secret
 * );
 * 
 * ✔️ Comparación segura
 * 
 * ✔️ Si todo está bien → no hace nada
 * 
 * ✔️ Si algo falla → excepción
 * 
 */