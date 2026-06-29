package trustAndSafety.infrastructure.didit.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiditStartVerificationResponse(
        
        @JsonProperty("session_id")
        String sessionId,

        @JsonProperty("url")
        String url,

        @JsonProperty("status")
        String status

) {
}
