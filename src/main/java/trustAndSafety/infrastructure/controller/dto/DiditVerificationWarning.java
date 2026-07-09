package trustAndSafety.infrastructure.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DiditVerificationWarning(

    @JsonProperty("risk")
    String risk

) {
}