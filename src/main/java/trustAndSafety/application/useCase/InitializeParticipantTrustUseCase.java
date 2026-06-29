package trustAndSafety.application.useCase;

import shared.domain.ports.IdGenerator;
import trustAndSafety.application.command.InitializeParticipantTrustCommand;
import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.domain.vo.ParticipantTrustId;

public class InitializeParticipantTrustUseCase {
    private final ParticipantTrustRepository repository;
    private final IdGenerator idGenerator;

    public InitializeParticipantTrustUseCase(
            ParticipantTrustRepository repository,
            IdGenerator idGenerator) {

        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    public void execute(
            InitializeParticipantTrustCommand command) {

        ParticipantTrustId id = ParticipantTrustId.of(
                idGenerator.generate());

        ParticipantTrust trust = ParticipantTrust.create(
                id,
                command.participantId());

        repository.save(trust);
    }
}
