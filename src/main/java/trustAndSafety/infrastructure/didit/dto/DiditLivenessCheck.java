package trustAndSafety.infrastructure.didit.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import trustAndSafety.infrastructure.controller.dto.DiditVerificationWarning;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiditLivenessCheck(
        String nodeId,
        String status,
        String method,
        Double score,
        List<DiditVerificationWarning> warnings
) {
}
