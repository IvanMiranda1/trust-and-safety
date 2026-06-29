package trustAndSafety.application.useCase;

import shared.domain.ports.IdGenerator;
import trustAndSafety.application.command.CreateParticipantIdentityCommand;
import trustAndSafety.domain.aggregate.ParticipantIdentity;
import trustAndSafety.domain.repositorys.ParticipantIdentityRepository;
import trustAndSafety.domain.vo.ParticipantIdentityId;

public class CreateParticipantIdentityUseCase {
    private final ParticipantIdentityRepository repository;
    private final IdGenerator idGenerator;

    public CreateParticipantIdentityUseCase(ParticipantIdentityRepository repository, IdGenerator idGenerator) {
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    public void execute(CreateParticipantIdentityCommand command) {
        ParticipantIdentityId id = ParticipantIdentityId.of(idGenerator.generate());

        ParticipantIdentity newParticipantIdentity = ParticipantIdentity.create(
                id,
                command.participantId(),
                command.fullName(),
                command.dateOfBirth(),
                command.nationality(),
                command.documentType(),
                command.documentNumber());

        repository.save(newParticipantIdentity);

    }
}
