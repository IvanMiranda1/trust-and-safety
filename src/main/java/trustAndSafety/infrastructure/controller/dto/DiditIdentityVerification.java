package trustAndSafety.infrastructure.controller.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DiditIdentityVerification(

        @JsonProperty("status")
        String status,

        @JsonProperty("document_type")
        String documentType,

        @JsonProperty("document_number")
        String documentNumber,

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        @JsonProperty("date_of_birth")
        String dateOfBirth,

        @JsonProperty("issuing_state")
        String issuingState,

        @JsonProperty("warnings")
        List<DiditVerificationWarning> warnings

) {
}
