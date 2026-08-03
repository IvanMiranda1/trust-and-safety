package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import shared.infrastructure.adapter.FakeClock;
import shared.infrastructure.adapter.FakeIdGenerator;
import shared.infrastructure.adapter.FakeIdentityVerificationProvider;
import trustAndSafety.application.command.InitializeParticipantTrustCommand;
import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.ProviderVerificationStatus;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.bootstrap.TestApplicationFactory;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.aggregate.ParticipantIdentity;
import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.enums.VerificationStatus;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;

class TrustAndSafetyApplicationIntegrationTest {

        private TestApplicationFactory application;

        FakeClock fakeClock = new FakeClock();
        FakeIdGenerator fakeIdGenerator = new FakeIdGenerator();
        ProviderReference providerReference = ProviderReference.of("provider-ref-1");
        VerificationUrl verificationUrl = VerificationUrl.of("https://didit.com/session/1");
        ProviderVerificationResult providerVerificationResult =
            new ProviderVerificationResult(

                    providerReference,

                    ProviderVerificationStatus.APPROVED,

                    "Ivo",

                    "De Nazaret",

                    LocalDate.of(1998, 1, 1),

                    Nationality.of("ARG"),

                    DocumentType.NATIONAL_ID,

                    DocumentNumber.of("12345678"),

                    null);
        FakeIdentityVerificationProvider fakeIdentityVerificationProvider = new FakeIdentityVerificationProvider(providerReference, verificationUrl, providerVerificationResult);

        @BeforeEach
        void setUp() {
                application = new TestApplicationFactory(fakeClock, fakeIdGenerator, fakeIdentityVerificationProvider);
        }

        @Test
        void should_complete_identity_verification_flow() {

                ParticipantId participantId = ParticipantId.of("participant-1");

                // 1 - Inicializamos ParticipantTrust
                application.initializeParticipantTrustUseCase()
                                .execute(new InitializeParticipantTrustCommand(participantId));

                // 2 - Iniciamos la verificación
                StartIdentityVerificationResponse response = application.startIdentityVerificationUseCase()
                                .execute(
                                                new StartIdentityVerificationCommand(
                                                                participantId));

                assertNotNull(response.verificationUrl());

                // 3 - Simulamos el webhook aprobado
                ProviderReference providerReference = ProviderReference.of("provider-ref-1");


                application.processProviderVerificationResultUseCase()
                                .execute(
                                                new ProcessProviderVerificationResultCommand(providerReference));

                // 4 - Assert IdentityVerification

                IdentityVerification verification = application.identityVerificationRepository()
                                .findByProviderReference(
                                                ProviderReference.of("provider-ref-1"))
                                .orElseThrow();

                assertEquals(
                                VerificationStatus.APPROVED,
                                verification.status());

                // 5 - Assert ParticipantIdentity

                ParticipantIdentity identity = application.participantIdentityRepository()
                                .findByParticipantId(participantId)
                                .orElseThrow();

                assertEquals(
                                FullName.of("Ivo", "De Nazaret"),
                                identity.fullName());

                // 6 - Assert ParticipantTrust

                ParticipantTrust trust = application.participantTrustRepository()
                                .findByParticipantId(participantId)
                                .orElseThrow();

                assertEquals(
                                TrustLevel.VERIFIED,
                                trust.trustLevel());
        }

}
