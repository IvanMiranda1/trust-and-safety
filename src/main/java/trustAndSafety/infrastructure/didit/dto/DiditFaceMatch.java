package trustAndSafety.infrastructure.didit.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import trustAndSafety.infrastructure.controller.dto.DiditVerificationWarning;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiditFaceMatch(
        String nodeId,
        String status,
        Double score,
        List<DiditVerificationWarning> warnings
) {
}
