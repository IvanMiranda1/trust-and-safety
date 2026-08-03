package trustAndSafety.domain.events;

import java.time.Instant;
import java.util.List;

import shared.application.events.DomainEvent;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;

public record IdentityVerificationRejected(
        IdentityVerificationId identityVerificationId,
        ParticipantId participantId,
        List<RejectionReason> rejectionReasons,
        Instant ocurredAt
) implements DomainEvent {}
