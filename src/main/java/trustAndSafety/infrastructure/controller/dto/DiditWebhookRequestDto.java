package trustAndSafety.infrastructure.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DiditWebhookRequestDto(

        @JsonProperty("event_id")
        String eventId,

        @JsonProperty("session_id")
        String sessionId,

        @JsonProperty("status")
        String status,

        @JsonProperty("webhook_type")
        String webhookType

) {
}
