package trustAndSafety.application.useCase;

import trustAndSafety.application.command.UpgradeTrustLevelCommand;
import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;

public class UpgradeTrustLevelUseCase {
    private final ParticipantTrustRepository repository;

    public UpgradeTrustLevelUseCase(
            ParticipantTrustRepository repository) {

        this.repository = repository;
    }

    public void execute(
            UpgradeTrustLevelCommand command) {

        ParticipantTrust participantTrust = repository.findByParticipantId(
                command.participantId())
                .orElseThrow();

        participantTrust.upgradeToVerified();

        repository.save(participantTrust);
    }
}
