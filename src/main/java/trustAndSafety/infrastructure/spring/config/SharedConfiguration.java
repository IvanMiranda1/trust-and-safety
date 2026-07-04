package trustAndSafety.infrastructure.spring.config;

import java.net.http.HttpClient;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

import shared.domain.ports.Clock;
import shared.domain.ports.IdGenerator;
import shared.infrastructure.adapter.SystemClock;
import shared.infrastructure.adapter.UuidIdGenerator;

@Configuration
public class SharedConfiguration {

    @Bean
    public Clock clock() {
        return new SystemClock();
    }

    @Bean
    public IdGenerator idGenerator() {
        return new UuidIdGenerator();
    }

    @Bean
    public HttpClient httpClient() {
        return HttpClient.newHttpClient();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
