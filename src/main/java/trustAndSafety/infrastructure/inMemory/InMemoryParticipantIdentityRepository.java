package trustAndSafety.infrastructure.inMemory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import trustAndSafety.domain.aggregate.ParticipantIdentity;
import trustAndSafety.domain.repositorys.ParticipantIdentityRepository;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantIdentityId;

public class InMemoryParticipantIdentityRepository implements ParticipantIdentityRepository {
    Map<ParticipantIdentityId, ParticipantIdentity> storage = new HashMap<>();

    @Override
    public void save(ParticipantIdentity participantIdentity) {

        storage.put(participantIdentity.id(), participantIdentity);
    }

    @Override
    public Optional<ParticipantIdentity> findById(ParticipantIdentityId id) {

        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<ParticipantIdentity> findByParticipantId(ParticipantId participantId) {
        return storage.values()
                .stream()
                .filter(identity -> identity.participantId().equals(participantId))
                .findFirst();
    }
}
