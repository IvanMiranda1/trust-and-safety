package trustAndSafety.infrastructure.spring.config;

import java.net.http.HttpClient;

import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.infrastructure.didit.DiditApiClient;
import trustAndSafety.infrastructure.didit.DiditIdentityVerificationProvider;
import trustAndSafety.infrastructure.didit.HttpDiditApiClient;
import trustAndSafety.infrastructure.didit.config.DiditProperties;

@Configuration
public class DiditConfiguration {

    @Bean
    public DiditApiClient diditApiClient(

            HttpClient httpClient,

            ObjectMapper objectMapper,

            DiditProperties properties) {

        return new HttpDiditApiClient(

                httpClient,

                objectMapper,

                properties);
    }

    @Bean
    public IdentityVerificationProvider identityVerificationProvider(
            DiditApiClient apiClient,
            DiditProperties diditProperties) {

        return new DiditIdentityVerificationProvider(apiClient, diditProperties);
    }

}
