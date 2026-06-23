package trustAndSafety.domain.events;

import java.time.Instant;

import shared.application.events.DomainEvent;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;

public record IdentityVerificationRejected(
        IdentityVerificationId identityVerificationId,
        ParticipantId participantId,
        RejectionReason rejectionReason,
        Instant ocurredAt
) implements DomainEvent {}
