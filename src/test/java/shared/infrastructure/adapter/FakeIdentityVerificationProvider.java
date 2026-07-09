package shared.infrastructure.adapter;

import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;

public class FakeIdentityVerificationProvider implements IdentityVerificationProvider {

    private final ProviderReference providerReference;
    private final VerificationUrl verificationUrl;
    private final ProviderVerificationResult verificationResult;

    public FakeIdentityVerificationProvider(
            ProviderReference providerReference,
            VerificationUrl verificationUrl) {

        this.providerReference = providerReference;
        this.verificationUrl = verificationUrl;
        this.verificationResult = null;
    }

    public FakeIdentityVerificationProvider(
            ProviderReference providerReference,
            VerificationUrl verificationUrl,
            ProviderVerificationResult verificationResult) {

        this.providerReference = providerReference;
        this.verificationUrl = verificationUrl;
        this.verificationResult = verificationResult;
    }
    
    @Override
    public ProviderVerificationSession startVerification(
            ParticipantId participantId) {

        return new ProviderVerificationSession(
                providerReference,
                verificationUrl);
    }

    @Override
    public ProviderVerificationResult retrieveVerificationResult(
            ProviderReference providerReference) {

        return verificationResult;
    }
}
