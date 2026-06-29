package trustAndSafety.infrastructure.didit;

import java.util.Objects;

import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationRequest;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationResponse;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;
//Adapter de IdentityVerification
//Traduce entre dos modelos distintos. ya que vendorData de didit es nuestro ParticipantId              
public final class DiditIdentityVerificationProvider
        implements IdentityVerificationProvider {

    private final DiditApiClient apiClient;
    private final DiditProperties properties;

    public DiditIdentityVerificationProvider(
            DiditApiClient apiClient,
            DiditProperties properties) {

        this.apiClient = Objects.requireNonNull(apiClient);
        this.properties = Objects.requireNonNull(properties);
    }

    @Override
    public ProviderVerificationSession startVerification(
            ParticipantId participantId) {

        DiditStartVerificationRequest request =
                new DiditStartVerificationRequest(

                        properties.workflowId(),

                        participantId.value(),

                        properties.callbackUrl());

        DiditStartVerificationResponse response =
                apiClient.startVerification(request);

        return new ProviderVerificationSession(
                ProviderReference.of(response.sessionId()),
                VerificationUrl.of(response.url()));
    }
}