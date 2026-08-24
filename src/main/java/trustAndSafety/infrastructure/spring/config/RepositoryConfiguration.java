package trustAndSafety.infrastructure.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import trustAndSafety.application.ports.out.WebhookInbox;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.repositorys.ParticipantIdentityRepository;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.infrastructure.inMemory.InMemoryIdentityVerificationRepository;
import trustAndSafety.infrastructure.inMemory.InMemoryParticipantIdentityRepository;
import trustAndSafety.infrastructure.inMemory.InMemoryParticipantTrustRepository;
import trustAndSafety.infrastructure.inMemory.InMemoryWebhookInbox;

@Configuration
public class RepositoryConfiguration {
    
    @Bean
    IdentityVerificationRepository identityVerificationRepository(){
        return new InMemoryIdentityVerificationRepository();
    }

    @Bean
    ParticipantIdentityRepository participantIdentityRepository(){
        return new InMemoryParticipantIdentityRepository();
    }

    @Bean
    ParticipantTrustRepository participantTrustRepository(){
        return new InMemoryParticipantTrustRepository();
    }

    @Bean
    WebhookInbox webhookInbox(){
        return new InMemoryWebhookInbox();
    }
}
