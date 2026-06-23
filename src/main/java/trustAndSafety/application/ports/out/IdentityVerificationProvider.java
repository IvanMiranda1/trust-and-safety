package trustAndSafety.application.ports.out;

import trustAndSafety.application.provider.ProviderVerificationSession;
import trustAndSafety.domain.vo.ParticipantId;

public interface IdentityVerificationProvider {

    ProviderVerificationSession startVerification(
            ParticipantId participantId);
            
}
