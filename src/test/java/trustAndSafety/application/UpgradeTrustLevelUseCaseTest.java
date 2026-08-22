package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import trustAndSafety.application.command.UpgradeTrustLevelCommand;
import trustAndSafety.application.useCase.UpgradeTrustLevelUseCase;
import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantTrustId;
import trustAndSafety.infrastructure.inMemory.InMemoryParticipantTrustRepository;

public class UpgradeTrustLevelUseCaseTest {

    @Test
    void shouldUpgradeTrustToVerified() {

        ParticipantTrustRepository repository = new InMemoryParticipantTrustRepository();

        ParticipantId participantId = ParticipantId.of("participant-1");

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                participantId);

        repository.save(participantTrust);

        UpgradeTrustLevelUseCase useCase = new UpgradeTrustLevelUseCase(repository);

        useCase.execute(
                new UpgradeTrustLevelCommand(
                        participantId));

        ParticipantTrust updated = repository.findByParticipantId(
                participantId)
                .orElseThrow();

        assertEquals(
                TrustLevel.VERIFIED,
                updated.trustLevel());
    }
}
