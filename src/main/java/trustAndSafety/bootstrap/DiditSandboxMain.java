package trustAndSafety.bootstrap;

import java.net.http.HttpClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import shared.application.ports.EventBus;
import shared.infrastructure.InMemoryEventBus;
import shared.infrastructure.adapter.UuidIdGenerator;
import trustAndSafety.application.command.StartIdentityVerificationCommand;
import trustAndSafety.application.provider.StartIdentityVerificationResponse;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.infrastructure.inMemory.InMemoryIdentityVerificationRepository;
import trustAndSafety.infrastructure.inMemory.InMemoryParticipantTrustRepository;
import trustAndSafety.infrastructure.didit.DiditIdentityVerificationProvider;
import trustAndSafety.infrastructure.didit.HttpDiditApiClient;
import trustAndSafety.infrastructure.didit.config.DiditProperties;
import trustAndSafety.infrastructure.didit.mapper.DiditVerificationResultMapper;

public class DiditSandboxMain {

    public static void main(String[] args) {

        EventBus eventBus = new InMemoryEventBus();
        /**
         * pequeño ISP/configuration smell: StartVerification depende indirectamente de
         * configuración de webhook que no necesita. No lo refactorizaría ahora;
         * anotaría la deuda y seguiría.
         */
        DiditProperties properties = new DiditProperties(
                System.getenv("DIDIT_API_KEY"),
                System.getenv("DIDIT_WORKFLOW_ID"),
                "https://verification.didit.me",
                "https://example.com/callback",
                System.getenv("DIDIT_WEBHOOK_SECRET"));

        HttpClient httpClient = HttpClient.newHttpClient();

        ObjectMapper objectMapper = new ObjectMapper();

        HttpDiditApiClient apiClient = new HttpDiditApiClient(
                httpClient,
                objectMapper,
                properties);

        DiditVerificationResultMapper verificationResultMapper = new DiditVerificationResultMapper();

        DiditIdentityVerificationProvider provider = new DiditIdentityVerificationProvider(
                apiClient,
                properties,
                verificationResultMapper);

        IdentityVerificationRepository repository = new InMemoryIdentityVerificationRepository();
        ParticipantTrustRepository trustRepository = new InMemoryParticipantTrustRepository();

        StartIdentityVerificationUseCase useCase = new StartIdentityVerificationUseCase(
                repository,
                trustRepository,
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