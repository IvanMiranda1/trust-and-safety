package trustAndSafety.domain.repositorys;

import java.util.Optional;

import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.vo.ParticipantId;

public interface ParticipantTrustRepository {
    void save(ParticipantTrust participantTrust);

    Optional<ParticipantTrust> findByParticipantId(
            ParticipantId participantId);
}
