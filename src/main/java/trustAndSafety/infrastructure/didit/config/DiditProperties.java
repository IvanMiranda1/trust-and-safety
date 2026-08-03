package trustAndSafety.infrastructure.didit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "didit")
public record DiditProperties(
        String apiKey,

        String workflowId,

        String baseUrl,

        String callbackUrl,

        String webhookSecret

) {
}