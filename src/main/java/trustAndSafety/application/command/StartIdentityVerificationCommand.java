package trustAndSafety.application.command;

import trustAndSafety.domain.vo.ParticipantId;

public record StartIdentityVerificationCommand(
        ParticipantId participantId
){}
