package trustAndSafety.infrastructure.didit;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;

import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.dto.DiditDecisionResponse;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationRequest;
import trustAndSafety.infrastructure.didit.dto.DiditStartVerificationResponse;

//No conoce dominio, Participant, Aggregate
//Solo conoce HTTP y JSON: Java → JSON → HTTP
public final class HttpDiditApiClient
                implements DiditApiClient {

        private final HttpClient httpClient;

        private final ObjectMapper objectMapper;

        private final DiditProperties properties;

        public HttpDiditApiClient(
                        HttpClient httpClient,
                        ObjectMapper objectMapper,
                        DiditProperties properties) {

                this.httpClient = Objects.requireNonNull(httpClient);
                this.objectMapper = Objects.requireNonNull(objectMapper);
                this.properties = Objects.requireNonNull(properties);
        }

        @Override
        public DiditStartVerificationResponse startVerification(
                        DiditStartVerificationRequest request) {

                try {

                        String body = objectMapper.writeValueAsString(request);
                        System.out.println("Request:");
                        System.out.println(body);

                        HttpRequest httpRequest = HttpRequest.newBuilder()
                                        .uri(URI.create(properties.baseUrl() + "/v3/session/"))
                                        .header("Content-Type", "application/json")
                                        .header("x-api-key", properties.apiKey())
                                        .POST(HttpRequest.BodyPublishers.ofString(body))
                                        .build();

                        HttpResponse<String> response = httpClient.send(
                                        httpRequest,
                                        HttpResponse.BodyHandlers.ofString());

                        System.out.println("Status: " + response.statusCode());
                        System.out.println("Response:");
                        System.out.println(response.body());

                        if (response.statusCode() != 201) {
                                throw new DiditApiException(

                                                "Didit returned status %d. Response: %s"
                                                                .formatted(
                                                                                response.statusCode(),
                                                                                response.body()));
                        }

                        return objectMapper.readValue(
                                        response.body(),
                                        DiditStartVerificationResponse.class);

                } catch (IOException e) {

                        throw new DiditApiException(
                                        "Error communicating with Didit", e);

                } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        throw new DiditApiException(
                                        "Thread interrupted while calling Didit", e);
                }
        }

        @Override
        public DiditDecisionResponse retrieveDecision(String sessionId) {

                try {

                        HttpRequest httpRequest = HttpRequest.newBuilder()
                                        .uri(URI.create(
                                                        properties.baseUrl()
                                                                        + "/v3/session/" + sessionId + "/decision"))
                                        .header("x-api-key", properties.apiKey())
                                        .GET()
                                        .build();

                        HttpResponse<String> response = httpClient.send(
                                        httpRequest,
                                        HttpResponse.BodyHandlers.ofString());

                        System.out.println("Status: " + response.statusCode());
                        System.out.println("Response:");
                        System.out.println(response.body());

                        if (response.statusCode() != 200) {

                                throw new DiditApiException(
                                                "Didit returned status %d. Response: %s"
                                                                .formatted(
                                                                                response.statusCode(),
                                                                                response.body()));
                        }

                        return objectMapper.readValue(
                                        response.body(),
                                        DiditDecisionResponse.class);

                } catch (IOException e) {

                        throw new DiditApiException(
                                        "Error communicating with Didit", e);

                } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        throw new DiditApiException(
                                        "Thread interrupted while calling Didit", e);
                }
        }

}
/**
 * StartIdentityVerificationUseCase
 * │
 * │ ParticipantId
 * ▼
 * IdentityVerificationProvider
 * │
 * ▼
 * DiditIdentityVerificationProvider
 * │
 * │ Traduce Application → Didit
 * ▼
 * DiditStartVerificationRequest
 * │
 * ▼
 * DiditApiClient
 * │
 * ▼
 * HttpDiditApiClient
 * │
 * │ Java → JSON → HTTP
 * ▼
 * ──────── INTERNET ────────
 * ▼
 * Didit
 */

// Y despues

/**
 * Didit
 * │
 * ▼
 * JSON
 * │
 * ▼
 * DiditStartVerificationResponse
 * │
 * ▼
 * ProviderVerificationSession
 * │
 * ▼
 * StartIdentityVerificationUseCase
 */