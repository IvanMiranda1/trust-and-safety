package trustAndSafety.application.eventHandlers;

import shared.domain.DomainEventHandler;
import trustAndSafety.application.command.UpgradeTrustLevelCommand;
import trustAndSafety.application.useCase.UpgradeTrustLevelUseCase;
import trustAndSafety.domain.events.IdentityVerificationApproved;

public class UpgradeTrustLevelOnVerificationApprovedHandler
        implements DomainEventHandler<IdentityVerificationApproved> {
            
    public final UpgradeTrustLevelUseCase useCase;

    public UpgradeTrustLevelOnVerificationApprovedHandler(UpgradeTrustLevelUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(IdentityVerificationApproved event) {
        useCase.execute(
                new UpgradeTrustLevelCommand(
                        event.participantId()));
    }
}
