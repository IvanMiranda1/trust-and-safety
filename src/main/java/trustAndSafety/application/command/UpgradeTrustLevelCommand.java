package trustAndSafety.application.command;

import trustAndSafety.domain.vo.ParticipantId;

public record UpgradeTrustLevelCommand(
        ParticipantId participantId) {
}
