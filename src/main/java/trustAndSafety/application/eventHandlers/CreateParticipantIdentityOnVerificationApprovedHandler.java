package trustAndSafety.application.eventHandlers;

import shared.domain.DomainEventHandler;
import trustAndSafety.application.command.CreateParticipantIdentityCommand;
import trustAndSafety.application.useCase.CreateParticipantIdentityUseCase;
import trustAndSafety.domain.events.IdentityVerificationApproved;

public class CreateParticipantIdentityOnVerificationApprovedHandler
        implements DomainEventHandler<IdentityVerificationApproved> {

    private final CreateParticipantIdentityUseCase useCase;

    public CreateParticipantIdentityOnVerificationApprovedHandler(
            CreateParticipantIdentityUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(IdentityVerificationApproved event) {
        useCase.execute(
                new CreateParticipantIdentityCommand(
                        event.participantId(),
                        event.fullName(),
                        event.dateOfBirth(),
                        event.nationality(),
                        event.documentType(),
                        event.documentNumber()));
    }
}

/**
 * Se crea el IdentityVerification en el modulo, una vez que se aprobo se emite
 * el IdentityVerificationApproved y ahi es donde entra este handler
 */