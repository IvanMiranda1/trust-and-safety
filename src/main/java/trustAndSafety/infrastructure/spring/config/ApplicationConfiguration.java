package trustAndSafety.infrastructure.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import shared.application.ports.EventBus;
import shared.domain.ports.Clock;
import shared.domain.ports.IdGenerator;
import trustAndSafety.application.eventHandlers.CreateParticipantIdentityOnVerificationApprovedHandler;
import trustAndSafety.application.eventHandlers.UpgradeTrustLevelOnVerificationApprovedHandler;
import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.ports.out.WebhookInbox;
import trustAndSafety.application.useCase.CreateParticipantIdentityUseCase;
import trustAndSafety.application.useCase.InitializeParticipantTrustUseCase;
import trustAndSafety.application.useCase.ProcessDiditWebhookUseCase;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.application.useCase.UpgradeTrustLevelUseCase;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.repositorys.ParticipantIdentityRepository;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;

@Configuration
public class ApplicationConfiguration {

    // UseCases
    @Bean
    InitializeParticipantTrustUseCase initializeParticipantTrustUseCase(
            ParticipantTrustRepository repository,
            IdGenerator idGenerator) {
        return new InitializeParticipantTrustUseCase(
                repository,
                idGenerator);
    }

    @Bean
    CreateParticipantIdentityUseCase createParticipantIdentityUseCase(ParticipantIdentityRepository repository,
            IdGenerator idGenerator) {
        return new CreateParticipantIdentityUseCase(
                repository,
                idGenerator);
    }

    @Bean
    UpgradeTrustLevelUseCase upgradeTrustLevelUseCase(
            ParticipantTrustRepository repository) {
        return new UpgradeTrustLevelUseCase(repository);
    }

    @Bean
    ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase(
            IdentityVerificationRepository repository,
            Clock clock,
            EventBus eventBus,
            IdentityVerificationProvider identityVerificationProvider) {
        return new ProcessProviderVerificationResultUseCase(
                repository,
                clock,
                eventBus,
                identityVerificationProvider);
    }

    @Bean
    StartIdentityVerificationUseCase startIdentityVerificationUseCase(IdentityVerificationRepository repository,
        ParticipantTrustRepository trustRepository,
            IdGenerator idGenerator,
            IdentityVerificationProvider identityVerificationProvider, EventBus eventBus) {
        return new StartIdentityVerificationUseCase(
                repository,
                trustRepository,
                idGenerator,
                identityVerificationProvider,
                eventBus);
    }

    @Bean
    ProcessDiditWebhookUseCase processDiditWebhookUseCase(
            WebhookInbox webhookInbox,
            ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase) {

        return new ProcessDiditWebhookUseCase(
                webhookInbox,
                processProviderVerificationResultUseCase);
    }

    // Handlers
    @Bean
    CreateParticipantIdentityOnVerificationApprovedHandler createParticipantIdentityOnVerificationApprovedHandler(
            CreateParticipantIdentityUseCase useCase) {
        return new CreateParticipantIdentityOnVerificationApprovedHandler(useCase);
    }

    @Bean
    UpgradeTrustLevelOnVerificationApprovedHandler upgradeTrustLevelOnVerificationApprovedHandler(
            UpgradeTrustLevelUseCase useCase) {
        return new UpgradeTrustLevelOnVerificationApprovedHandler(useCase);
    }
}
/**
 * UseCases simples
 * ↓
 * UseCases Complejos
 * ↓
 * Handlers
 */