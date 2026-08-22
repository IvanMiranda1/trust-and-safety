package trustAndSafety.infrastructure.inMemory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.domain.vo.ParticipantId;

public class InMemoryParticipantTrustRepository
        implements ParticipantTrustRepository {

    private final Map<ParticipantId, ParticipantTrust> storage =
            new HashMap<>();

    @Override
    public void save(
            ParticipantTrust participantTrust) {

        storage.put(
                participantTrust.participantId(),
                participantTrust);
    }

    @Override
    public Optional<ParticipantTrust> findByParticipantId(
            ParticipantId participantId) {

        return Optional.ofNullable(
                storage.get(participantId));
    }
}
