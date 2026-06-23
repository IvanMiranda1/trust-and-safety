package trustAndSafety.application.provider;

import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;

public record ProviderVerificationSession(
        ProviderReference providerReference,
        VerificationUrl verificationUrl

) {
}
