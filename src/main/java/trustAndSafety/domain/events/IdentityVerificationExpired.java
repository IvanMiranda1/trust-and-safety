    package trustAndSafety.domain.events;

import shared.application.events.DomainEvent;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;

public record IdentityVerificationExpired(
        IdentityVerificationId identityVerificationId,
        ParticipantId participantId
) implements DomainEvent {}
