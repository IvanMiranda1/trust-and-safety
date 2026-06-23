package trustAndSafety.domain.repositorys;

import java.util.Optional;

import trustAndSafety.domain.aggregate.ParticipantIdentity;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantIdentityId;

public interface ParticipantIdentityRepository {
    
    void save(ParticipantIdentity participantIdentity);
    Optional<ParticipantIdentity> findById(ParticipantIdentityId id);
    Optional<ParticipantIdentity> findByParticipantId(ParticipantId id);
}
