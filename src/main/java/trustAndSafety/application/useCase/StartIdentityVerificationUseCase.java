package trustAndSafety.application.useCase;

import shared.application.ports.EventBus;
import shared.domain.ports.IdGenerator;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantTrustId;
import trustAndSafety.infrastructure.didit.dto.ProviderVerificationSession;

public class StartIdentityVerificationUseCase {

    private final IdentityVerificationRepository repository;
    private final ParticipantTrustRepository participantTrustRepository;
    private final IdGenerator idGenerator;
    private final IdentityVerificationProvider identityVerificationProvider;
    private final EventBus eventBus;

    public StartIdentityVerificationUseCase(
            IdentityVerificationRepository repository,
            ParticipantTrustRepository participantTrustRepository,
            IdGenerator idGenerator,
            IdentityVerificationProvider identityVerificationProvider,
            EventBus eventBus) {

        this.repository = repository;
        this.participantTrustRepository = participantTrustRepository;
        this.idGenerator = idGenerator;
        this.identityVerificationProvider = identityVerificationProvider;
        this.eventBus = eventBus;
    }

    public StartIdentityVerificationResponse execute(
            StartIdentityVerificationCommand command) {

        ensureParticipantTrustExists(command.participantId());

        IdentityVerificationId id =
                IdentityVerificationId.of(idGenerator.generate());


        ProviderVerificationSession session =
                identityVerificationProvider.startVerification(
                        command.participantId());

        IdentityVerification identityVerification =
                IdentityVerification.create(
                        id,
                        command.participantId());

        identityVerification.submit(
                session.providerReference(),
                session.verificationUrl());

        System.out.println("Session_id : "+session.providerReference());

        
        repository.save(identityVerification);

        eventBus.publish(
                identityVerification.pullDomainEvents());

        return new StartIdentityVerificationResponse(
                session.verificationUrl());
    }

    private void ensureParticipantTrustExists(
            ParticipantId participantId) {

        if (participantTrustRepository
                .findByParticipantId(participantId)
                .isPresent()) {
            return;
        }

        ParticipantTrust participantTrust =
                ParticipantTrust.create(
                        ParticipantTrustId.of(idGenerator.generate().toString()),
                        participantId);

        participantTrustRepository.save(participantTrust);
    }
}
/**
 * Flujo:
 *
 * Participant
 * ↓
 * StartIdentityVerificationCommand
 * ↓
 * StartIdentityVerificationUseCase
 * ↓
 * IdentityVerificationProvider
 * ↓
 * Didit
 * ↓
 * ProviderVerificationSession
 * ↓
 * IdentityVerification.create()
 * ↓
 * PENDING
 * ↓
 * submit()
 * ↓
 * SUBMITTED
 * ↓
 * repository.save()
 * ↓
 * eventBus.publish()
 * ↓
 * StartIdentityVerificationResponse
 *
 *
 * Responsabilidades:
 *
 * - generar IdentityVerificationId;
 * - iniciar la sesión en el proveedor externo; <- IMPORTANTE
 * - crear el aggregate;
 * - moverlo de PENDING a SUBMITTED;
 * - persistir la verificación;
 * - publicar los eventos producidos por el aggregate;
 * - devolver la URL de verificación al frontend.
 *
 *
 * Importante:
 *
 * La decisión final NO vuelve por este request.
 * Horas después Didit notificará el resultado mediante un Webhook,
 * el cual será procesado por ProcessProviderVerificationResultUseCase.
 */