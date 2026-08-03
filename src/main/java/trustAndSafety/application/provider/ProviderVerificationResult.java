package trustAndSafety.application.provider;

import java.time.LocalDate;
import java.util.List;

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
    List<RejectionReason> rejectionReasons
) {
    public ProviderVerificationResult {
        rejectionReasons = rejectionReasons == null
                ? List.of()
                : List.copyOf(rejectionReasons);
    }
}
/**
 * Con el constructor me ahorro el rejectionReasons != null 
 * Además List.copyOf evita que alguien modifique externamente la lista del result.
 */