package trustAndSafety.domain.events;

import java.util.List;

import shared.application.events.DomainEvent;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;

public record IdentityVerificationSentToReview(

        IdentityVerificationId identityVerificationId,
        ParticipantId participantId,
        List<RejectionReason> rejectionReasons

) implements DomainEvent {

    public IdentityVerificationSentToReview {
        rejectionReasons = rejectionReasons == null
                ? List.of()
                : List.copyOf(rejectionReasons);
    }
    
}
