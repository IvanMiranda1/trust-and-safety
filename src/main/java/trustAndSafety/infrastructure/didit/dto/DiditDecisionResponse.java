package trustAndSafety.infrastructure.didit.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import trustAndSafety.infrastructure.controller.dto.DiditIdentityVerification;

public record DiditDecisionResponse(

        @JsonProperty("session_id")
        String sessionId,

        @JsonProperty("status")
        String status,

        @JsonProperty("id_verifications")
        List<DiditIdentityVerification> idVerifications

) {
}
