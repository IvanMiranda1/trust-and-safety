package trustAndSafety.domain.events;

import shared.application.events.DomainEvent;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;

public record IdentityVerificationSubmitted(
        IdentityVerificationId identityVerificationId,
        ParticipantId participantId
) implements DomainEvent {}
