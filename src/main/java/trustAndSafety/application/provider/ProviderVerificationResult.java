package trustAndSafety.application.provider;

import java.time.LocalDate;

import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ProviderReference;

public record ProviderVerificationResult(
    ProviderReference providerReference,
    ProviderVerificationStatus status,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Nationality nationality,
    DocumentType documentType,
    DocumentNumber documentNumber,
    RejectionReason rejectionReason//
) {
    
}
