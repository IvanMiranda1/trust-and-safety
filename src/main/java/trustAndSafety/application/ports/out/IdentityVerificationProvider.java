package trustAndSafety.application.ports.out;

import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;

public interface IdentityVerificationProvider {

    ProviderVerificationSession startVerification(
            ParticipantId participantId);

    // para consultar /decision luego del webhook
    ProviderVerificationResult retrieveVerificationResult(
            ProviderReference providerReference);
}
