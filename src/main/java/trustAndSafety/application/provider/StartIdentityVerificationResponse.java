package trustAndSafety.application.provider;

import trustAndSafety.domain.vo.VerificationUrl;

public record StartIdentityVerificationResponse(
        VerificationUrl verificationUrl
) {
}
