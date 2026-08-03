package trustAndSafety.infrastructure.didit;

import java.util.Objects;

import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.dto.DiditDecisionResponse;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationRequest;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationResponse;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;
import trustAndSafety.infrastructure.didit.mapper.DiditVerificationResultMapper;

public final class DiditIdentityVerificationProvider
        implements IdentityVerificationProvider {

    private final DiditApiClient apiClient;
    private final DiditProperties properties;
    private final DiditVerificationResultMapper verificationResultMapper;

    public DiditIdentityVerificationProvider(
            DiditApiClient apiClient,
            DiditProperties properties,
            DiditVerificationResultMapper verificationResultMapper) {

        this.apiClient = Objects.requireNonNull(apiClient);
        this.properties = Objects.requireNonNull(properties);
        this.verificationResultMapper = Objects.requireNonNull(verificationResultMapper);
    }

    @Override
    public ProviderVerificationSession startVerification(
            ParticipantId participantId) {

        DiditStartVerificationRequest request = new DiditStartVerificationRequest(
                properties.workflowId(),
                participantId.value(),
                properties.callbackUrl());

        DiditStartVerificationResponse response = apiClient.startVerification(request);

        return new ProviderVerificationSession(
                ProviderReference.of(response.sessionId()),
                VerificationUrl.of(response.url()));
    }

    @Override
    public ProviderVerificationResult retrieveVerificationResult(
            ProviderReference providerReference) {
                
        // GET a didit /v3/session/{id}/decision
        DiditDecisionResponse decision = apiClient.retrieveDecision(
                providerReference.value());

        // mapper
        return verificationResultMapper.toProviderResult(decision);
    }
}