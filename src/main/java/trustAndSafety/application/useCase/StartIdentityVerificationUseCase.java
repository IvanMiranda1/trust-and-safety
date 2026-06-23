package trustAndSafety.application.useCase;

import shared.application.ports.EventBus;
import shared.domain.ports.IdGenerator;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.provider.ProviderVerificationSession;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.vo.IdentityVerificationId;

public class StartIdentityVerificationUseCase {

    private final IdentityVerificationRepository repository;
    private final IdGenerator idGenerator;
    private final IdentityVerificationProvider identityVerificationProvider;
    private final EventBus eventBus;

    public StartIdentityVerificationUseCase(IdentityVerificationRepository repository, IdGenerator idGenerator,
            IdentityVerificationProvider identityVerificationProvider, EventBus eventBus) {
        this.repository = repository;
        this.idGenerator = idGenerator;
        this.identityVerificationProvider = identityVerificationProvider;
        this.eventBus = eventBus;
    }

    public StartIdentityVerificationResponse execute(StartIdentityVerificationCommand command) {
        IdentityVerificationId id = IdentityVerificationId.of(idGenerator.generate());

        ProviderVerificationSession session = identityVerificationProvider
                .startVerification(command.participantId());

        IdentityVerification identityVerification = IdentityVerification
                .create(id,
                        command.participantId());

        identityVerification.submit(
                session.providerReference(),
                session.verificationUrl());

        repository.save(identityVerification);

        eventBus.publish(
                identityVerification.pullDomainEvents()
        );
        return new StartIdentityVerificationResponse(
                session.verificationUrl()
        );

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