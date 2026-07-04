package trustAndSafety.infrastructure.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import shared.infrastructure.InMemoryEventBus;
import trustAndSafety.application.eventHandlers.CreateParticipantIdentityOnVerificationApprovedHandler;
import trustAndSafety.application.eventHandlers.UpgradeTrustLevelOnVerificationApprovedHandler;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import shared.application.ports.EventBus;

@Configuration
public class EventConfiguration {

    @Bean
    public InMemoryEventBus eventBus(
            CreateParticipantIdentityOnVerificationApprovedHandler createParticipantIdentityHandler,
            UpgradeTrustLevelOnVerificationApprovedHandler upgradeTrustLevelHandler) {
        InMemoryEventBus eventBus = new InMemoryEventBus();

        eventBus.register(
                IdentityVerificationApproved.class,
                createParticipantIdentityHandler);

        eventBus.register(
                IdentityVerificationApproved.class,
                upgradeTrustLevelHandler);
                
        return eventBus;
    }

}

/**
 * Conceptualmente:
 * 
 * @Bean
 *       InMemoryEventBus
 * 
 *       ↓
 * 
 *       register(handler1)
 * 
 *       ↓
 * 
 *       register(handler2)
 */