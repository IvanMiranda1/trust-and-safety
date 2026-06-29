package trustAndSafety.application.command;

import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;

public record CreateParticipantIdentityCommand(

        ParticipantId participantId,
        FullName fullName,
        DateOfBirth dateOfBirth,
        Nationality nationality,
        DocumentType documentType,
        DocumentNumber documentNumber

) {}
