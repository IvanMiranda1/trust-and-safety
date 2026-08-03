package trustAndSafety.infrastructure.spring.config;

import java.net.http.HttpClient;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

import shared.domain.ports.Clock;
import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.infrastructure.didit.DiditApiClient;
import trustAndSafety.infrastructure.didit.DiditIdentityVerificationProvider;
import trustAndSafety.infrastructure.didit.HttpDiditApiClient;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.mapper.DiditVerificationResultMapper;
import trustAndSafety.infrastructure.didit.mapper.DiditWebhookMapper;
import trustAndSafety.infrastructure.didit.security.DiditWebhookSignatureVerifier;
import trustAndSafety.infrastructure.didit.security.HmacDiditWebhookSignatureVerifier;

@Configuration
public class DiditConfiguration {

    @Bean
    public DiditApiClient diditApiClient(

            HttpClient httpClient,

            ObjectMapper objectMapper,

            DiditProperties properties) {

        System.out.println("apikey: " + properties.apiKey());
        System.out.println(properties.workflowId());
        System.out.println(properties.webhookSecret());

        return new HttpDiditApiClient(

                httpClient,

                objectMapper,

                properties);
    }

    @Bean
    public DiditVerificationResultMapper diditVerificationResultMapper() {

        return new DiditVerificationResultMapper();
    }

    @Bean
    public IdentityVerificationProvider identityVerificationProvider(
            DiditApiClient apiClient,
            DiditProperties diditProperties,
            DiditVerificationResultMapper verificationResultMapper) {

        return new DiditIdentityVerificationProvider(apiClient, diditProperties, verificationResultMapper);
    }

    @Bean
    public DiditWebhookSignatureVerifier diditWebhookSignatureVerifier(DiditProperties diditProperties, Clock clock) {

        return new HmacDiditWebhookSignatureVerifier(
                diditProperties,
                clock);
    }

    @Bean
    public DiditWebhookMapper diditWebhookMapper() {
        return new DiditWebhookMapper();
    }
}
