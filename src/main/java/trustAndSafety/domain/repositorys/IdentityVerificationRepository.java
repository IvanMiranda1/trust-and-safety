package trustAndSafety.domain.repositorys;

import java.time.LocalDate;
import java.util.Optional;

import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;

public interface IdentityVerificationRepository {

        void save(IdentityVerification identityVerification);

        Optional<IdentityVerification> findById(
                        IdentityVerificationId identityVerificationId);

        Optional<IdentityVerification> findByProviderReference(
                        ProviderReference providerReference);

        boolean existsActiveVerification(
                        ParticipantId participantId);

        // utilizado por policy
        // ¿Cuántas verificaciones inició esta participante hoy?
        long countStartedToday(
                        ParticipantId participantId, LocalDate today);
}
