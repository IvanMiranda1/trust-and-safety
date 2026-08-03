package trustAndSafety.infrastructure.controller.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiditIdentityVerification(
        
        @JsonProperty("status")
        String status,

        @JsonProperty("document_type")
        String documentType,

        @JsonProperty("document_number")
        String documentNumber,

        @JsonProperty("expiration_date")
        String expirationDate,

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        @JsonProperty("date_of_birth")
        String dateOfBirth,

        @JsonProperty("nationality")
        String nationality,

        @JsonProperty("issuing_state")
        String documentIssuingState,

        @JsonProperty("warnings")
        List<DiditVerificationWarning> warnings
        
) {
}
