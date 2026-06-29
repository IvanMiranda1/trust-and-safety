package trustAndSafety.bootstrap;

import java.net.http.HttpClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import shared.application.ports.EventBus;
import shared.infrastructure.InMemoryEventBus;
import shared.infrastructure.adapter.UuidIdGenerator;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.infrastructure.InMemoryIdentityVerificationRepository;
import trustAndSafety.infrastructure.didit.DiditIdentityVerificationProvider;
import trustAndSafety.infrastructure.didit.HttpDiditApiClient;
import trustAndSafety.infrastructure.didit.config.DiditProperties;

public class DiditSandboxMain {

    public static void main(String[] args) {

        EventBus eventBus = new InMemoryEventBus();

        DiditProperties properties = new DiditProperties(

                "***REMOVED_API_KEY***",

                "***REMOVED_WORKFLOW_ID***",

                "https://verification.didit.me",

                "https://example.com/callback");

        HttpClient httpClient = HttpClient.newHttpClient();

        ObjectMapper objectMapper = new ObjectMapper();

        HttpDiditApiClient apiClient = new HttpDiditApiClient(
                httpClient,
                objectMapper,
                properties);

        DiditIdentityVerificationProvider provider = new DiditIdentityVerificationProvider(
                apiClient,
                properties);

        IdentityVerificationRepository repository = new InMemoryIdentityVerificationRepository();

        StartIdentityVerificationUseCase useCase = new StartIdentityVerificationUseCase(
                repository,
                new UuidIdGenerator(),
                provider,
                eventBus);

        StartIdentityVerificationResponse response = useCase.execute(

                new StartIdentityVerificationCommand(

                        ParticipantId.of("participant-1")));

        System.out.println();

        System.out.println("Verification URL:");

        System.out.println(response.verificationUrl());
    }
}