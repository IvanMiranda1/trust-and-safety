package trustAndSafety.application.ports.out;

import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;

public interface IdentityVerificationProvider {

    ProviderVerificationSession startVerification(
            ParticipantId participantId);
            
}
//xd