package trustAndSafety.infrastructure.didit.dto;

import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;

public record ProviderVerificationSession(
        ProviderReference providerReference,
        VerificationUrl verificationUrl

) {
}
