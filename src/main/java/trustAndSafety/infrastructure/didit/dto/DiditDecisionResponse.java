package trustAndSafety.infrastructure.didit.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import trustAndSafety.infrastructure.controller.dto.DiditIdentityVerification;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiditDecisionResponse(

        @JsonProperty("session_id")
        String sessionId,

        @JsonProperty("status")
        String status,

        @JsonProperty("id_verifications")
        List<DiditIdentityVerification> idVerifications,

        @JsonProperty("liveness_checks")
        List<DiditLivenessCheck> livenessChecks,

        @JsonProperty("face_matches")
        List<DiditFaceMatch> faceMatches 

) {
}
