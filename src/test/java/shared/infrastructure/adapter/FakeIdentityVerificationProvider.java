package shared.infrastructure.adapter;

import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;

public class FakeIdentityVerificationProvider implements IdentityVerificationProvider {

    private ProviderReference providerReference;
    private VerificationUrl verificationUrl;

    public FakeIdentityVerificationProvider(ProviderReference providerReference, VerificationUrl verificationUrl) {
        this.providerReference = providerReference;
        this.verificationUrl = verificationUrl;
    }

    @Override
    public ProviderVerificationSession startVerification(
            ParticipantId participantId) {

        return new ProviderVerificationSession(
                providerReference,
                verificationUrl
            );

    }

}
