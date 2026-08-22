package trustAndSafety.infrastructure.inMemory;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;

public class InMemoryIdentityVerificationRepository implements IdentityVerificationRepository {

    Map<IdentityVerificationId, IdentityVerification> storage = new HashMap<>();

    @Override
    public void save(IdentityVerification identityVerification) {

        storage.put(identityVerification.id(), identityVerification);
    }

    @Override
    public Optional<IdentityVerification> findById(IdentityVerificationId id) {

        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<IdentityVerification> findByProviderReference(ProviderReference providerReference) {

        return storage.values()
                .stream()
                .filter(v -> providerReference.equals(v.providerReference()))
                .findFirst();
    }

    @Override
    public boolean existsActiveVerification(ParticipantId participantId) {

        return storage.values()
                .stream()
                .anyMatch(v -> v.participantId().equals(participantId)
                        && v.status().isActive());
    }

    @Override
    public long countStartedToday(
            ParticipantId participantId,
            LocalDate today) {

        return storage.values()
                .stream()
                .filter(verification -> verification.participantId().equals(participantId))
                .filter(verification -> verification.createdAt()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .equals(today))
                .count();
    }

}
