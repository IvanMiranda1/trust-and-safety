package trustAndSafety.infrastructure.didit;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.ProviderVerificationStatus;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.controller.dto.DiditIdentityVerification;
import trustAndSafety.infrastructure.controller.dto.DiditVerificationWarning;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.dto.DiditDecisionResponse;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationRequest;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationResponse;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;

//Adapter de IdentityVerification
//Traduce entre dos modelos distintos. ya que vendorData de didit es nuestro ParticipantId
//Es el unico adaptador que habla lenguaje de dominio por usar ParticipantId          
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

                DiditDecisionResponse decision = apiClient.retrieveDecision(providerReference.value());

                DiditIdentityVerification identityVerification = decision.idVerifications().getFirst();

                return new ProviderVerificationResult(

                                providerReference,

                                toProviderStatus(decision.status()),

                                identityVerification.firstName(),

                                identityVerification.lastName(),

                                LocalDate.parse(identityVerification.dateOfBirth()),

                                Nationality.of(identityVerification.issuingState()),

                                toDocumentType(identityVerification.documentType()),

                                DocumentNumber.of(identityVerification.documentNumber()),

                                toRejectionReason(identityVerification.warnings()));
        }

        private ProviderVerificationStatus toProviderStatus(String status) {

                return switch (status) {

                        case "Approved" -> ProviderVerificationStatus.APPROVED;

                        case "Declined" -> ProviderVerificationStatus.REJECTED;

                        default -> throw new IllegalArgumentException(
                                        "Unsupported final status: " + status);
                };
        }

        private DocumentType toDocumentType(String documentType) {

                return switch (documentType) {

                        case "Passport" -> DocumentType.PASSPORT;

                        case "Identity Card" -> DocumentType.NATIONAL_ID;

                        default -> throw new IllegalArgumentException(
                                        "Unknown document type: " + documentType);
                };
        }

        private RejectionReason toRejectionReason(
                        List<DiditVerificationWarning> warnings) {

                if (warnings == null || warnings.isEmpty()) {
                        return null;
                }

                String risk = warnings.getFirst().risk();

                return switch (risk) {

                        case "DOCUMENT_EXPIRED" ->
                                RejectionReason.DOCUMENT_EXPIRED;

                        case "LOW_FACE_MATCH_SIMILARITY" ->
                                RejectionReason.FACE_MISMATCH;

                        default ->
                                RejectionReason.UNKNOWN;
                };
        }
}