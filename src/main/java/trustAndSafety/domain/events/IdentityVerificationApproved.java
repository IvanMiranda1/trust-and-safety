package trustAndSafety.domain.events;

import java.time.Instant;


import shared.application.events.DomainEvent;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;

public record IdentityVerificationApproved(

        IdentityVerificationId identityVerificationId,

        ParticipantId participantId,

        FullName fullName,

        DateOfBirth dateOfBirth,

        Nationality nationality,

        DocumentType documentType,

        DocumentNumber documentNumber

        //Instant occurredAt

    ) implements DomainEvent {
        
    }
