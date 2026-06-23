package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import trustAndSafety.application.command.InitializeParticipantTrustCommand;
import trustAndSafety.application.useCase.InitializeParticipantTrustUseCase;
import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.events.ParticipantTrustRepository;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.infrastructure.InMemoryParticipantTrustRepository;
import trustAndSafety.shared.infrastructure.adapter.FakeIdGenerator;

class InitializeParticipantTrustUseCaseTest {

    @Test
    void shouldInitializeParticipantTrust() {

        ParticipantTrustRepository repository = new InMemoryParticipantTrustRepository();

        FakeIdGenerator idGenerator = new FakeIdGenerator("trust-1");

        InitializeParticipantTrustUseCase useCase = new InitializeParticipantTrustUseCase(
                repository,
                idGenerator);

        ParticipantId participantId = ParticipantId.of("participant-1");

        InitializeParticipantTrustCommand command = new InitializeParticipantTrustCommand(
                participantId);

        useCase.execute(command);

        ParticipantTrust trust = repository.findByParticipantId(participantId)
                .orElseThrow();

        assertEquals(
                TrustLevel.UNVERIFIED,
                trust.trustLevel());

        assertEquals(
                participantId,
                trust.participantId());

        assertEquals(
                "trust-1",
                trust.id().value());
    }
}
