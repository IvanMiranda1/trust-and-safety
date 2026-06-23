package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import shared.infrastructure.InMemoryEventBus;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.enums.VerificationStatus;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.InMemoryIdentityVerificationRepository;
import trustAndSafety.shared.infrastructure.adapter.FakeIdGenerator;
import trustAndSafety.shared.infrastructure.adapter.FakeIdentityVerificationProvider;

public class StartIdentityVerificationUseCaseTest {
    @Test
    void shouldStartIdentityVerification() {

        // Arrange
        IdentityVerificationRepository repository = new InMemoryIdentityVerificationRepository();
        
        FakeIdGenerator idGenerator = new FakeIdGenerator("verification-1");

        FakeIdentityVerificationProvider provider = new FakeIdentityVerificationProvider(
                ProviderReference.of("didit:req-123"),
                VerificationUrl.of("https://didit.com/session/123"));
        
        InMemoryEventBus eventBus = new InMemoryEventBus();

        StartIdentityVerificationUseCase startVerificationUSeCase = new StartIdentityVerificationUseCase(
                repository,
                idGenerator,
                provider,
                eventBus);

        // Act
        ParticipantId participantId = ParticipantId.of("participant-1");

        StartIdentityVerificationResponse response = startVerificationUSeCase.execute(
                new StartIdentityVerificationCommand(
                        participantId));

        // Assert
        IdentityVerification verification = repository.findById(IdentityVerificationId.of("verification-1"))
                .orElse(null);

        assertEquals(
                VerificationStatus.SUBMITTED,
                verification.status());
        assertEquals(
                ProviderReference.of("didit:req-123"),
                verification.providerReference());
        assertEquals(
                VerificationUrl.of("https://didit.com/session/123"),
                verification.verificationUrl());
        assertEquals(
                IdentityVerificationId.of("verification-1"),
                verification.id());
        assertEquals(
                participantId,
                verification.participantId());
        }
}