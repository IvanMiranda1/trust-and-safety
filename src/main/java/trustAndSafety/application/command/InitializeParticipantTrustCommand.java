package trustAndSafety.application.command;

import trustAndSafety.domain.vo.ParticipantId;

public record InitializeParticipantTrustCommand(
    ParticipantId participantId
) {}
