package trustAndSafety.application.useCase;

import shared.application.ports.EventBus;
import shared.domain.ports.Clock;
import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.VerifiedAt;

// ejecutado por ProcessDiditWebhookUseCase
public class ProcessProviderVerificationResultUseCase {

        private final IdentityVerificationRepository repository;
        private final Clock clock;
        private final EventBus eventBus;
        private final IdentityVerificationProvider identityVerificationProvider;

        public ProcessProviderVerificationResultUseCase(
                        IdentityVerificationRepository repository,
                        Clock clock,
                        EventBus eventBus,
                        IdentityVerificationProvider identityVerificationProvider) {

                this.repository = repository;
                this.clock = clock;
                this.eventBus = eventBus;
                this.identityVerificationProvider = identityVerificationProvider;
        }

        public void execute(ProcessProviderVerificationResultCommand command) {

                ProviderVerificationResult result = identityVerificationProvider.retrieveVerificationResult(
                                command.providerReference());

                IdentityVerification verification = repository
                                .findByProviderReference(result.providerReference())
                                .orElseThrow();

                switch (result.status()) {

                        case APPROVED -> verification.approve(

                                        VerifiedAt.of(clock.now()),

                                        FullName.of(
                                                        result.firstName(),
                                                        result.lastName()),

                                        DateOfBirth.of(
                                                        result.dateOfBirth()),

                                        result.nationality(),

                                        result.documentType(),

                                        result.documentNumber());

                        case REJECTED -> verification.reject(
                                        result.rejectionReasons());

                        case IN_REVIEW -> verification.markInReview(
                                        result.rejectionReasons());

                        case EXPIRED -> {
                                // A provider-reported expiration does not directly define the
                                // lifecycle of the internal aggregate.
                                //
                                // IdentityVerification expiration is a domain concern and may be
                                // triggered by an expiration policy, another module, or a future
                                // provider integration.
                                return;
                        }
                        
                        default -> {
                                return;
                        }
                }

                repository.save(verification);

                eventBus.publish(
                                verification.pullDomainEvents());
        }

}

/**
 * Didit
 * 
 * ↓
 * 
 * Webhook
 * (sessionId + status)
 * 
 * ↓
 * 
 * Controller
 * 
 * ↓
 * 
 * ProcessProviderVerificationResultUseCase
 * 
 * ↓
 * 
 * IdentityVerificationProvider
 * retrieveVerificationResult()
 * 
 * ↓
 * 
 * DiditApiClient
 * GET /decision
 * 
 * ↓
 * 
 * DiditDecisionResponse
 * 
 * ↓
 * 
 * ProviderVerificationResult
 * 
 * ↓
 * 
 * Dominio
 *
 * ---
 *
 * Responsabilidades:
 *
 * - recibir el resultado traducido del proveedor;
 * - localizar la IdentityVerification correspondiente;
 * - ejecutar la transición adecuada del aggregate;
 * - persistir los cambios;
 * - publicar los Domain Events producidos.
 *
 *
 * Importante:
 *
 * Este caso de uso NO conoce Didit.
 *
 * La traducción desde el JSON del proveedor hacia
 * ProviderVerificationResult ocurre previamente
 * dentro de Infrastructure. <-- Especificado abajo
 *
 * El aggregate es el responsable de producir:
 *
 * - IdentityVerificationApproved
 * - IdentityVerificationRejected
 * - IdentityVerificationExpired
 * - IdentityVerificationRenewalRequired
 *
 * Application solamente publica dichos eventos.
 */

/**
 * La aprobación es informada por el proveedor externo.
 *
 * El aggregate no obtiene estos datos por sí mismo;
 * recibe la información ya traducida por Application.
 *
 * approve() es responsable de:
 *
 * - validar la transición;
 * - establecer verifiedAt;
 * - cambiar el estado a APPROVED;
 * - producir IdentityVerificationApproved.
 */

/**
 * El cambio que ocurre previamente dentro de Infrastructure
 * es el translator, pieza que cambiaría según el proveedor.
 * 
 * Por ejemplo, con Didit: serian DiditWebhookController y
 * DiditWebhookTranslator
 * 
 * Webhook JSON
 * ↓
 * DiditWebhookController
 * ↓
 * DiditWebhookTranslator
 * ↓
 * ProviderVerificationResult
 * ↓
 * ProcessProviderVerificationResultUseCase
 * 
 */