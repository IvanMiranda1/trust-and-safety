package trustAndSafety.infrastructure.didit.config;

public record DiditProperties(
        String apiKey,

        String workflowId,

        String baseUrl,

        String callbackUrl

) {
}