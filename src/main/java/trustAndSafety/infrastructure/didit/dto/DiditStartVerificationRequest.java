package trustAndSafety.infrastructure.didit.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DiditStartVerificationRequest( 
    
    @JsonProperty("workflow_id")
    String workflowId,

    @JsonProperty("vendor_data")
    String vendorData,

    @JsonProperty("callback")
    String callback
){
    
}

