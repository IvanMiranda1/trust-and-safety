package trustAndSafety.bootstrap;

import java.time.Instant;
import java.time.LocalDate;

import shared.domain.ports.Clock;
import shared.domain.ports.IdGenerator;
import shared.infrastructure.InMemoryEventBus;
import trustAndSafety.application.eventHandlers.CreateParticipantIdentityOnVerificationApprovedHandler;
import trustAndSafety.application.eventHandlers.UpgradeTrustLevelOnVerificationApprovedHandler;
import trustAndSafety.application.ports.out.IdentityVerificationProvider;
import trustAndSafety.application.useCase.CreateParticipantIdentityUseCase;
import trustAndSafety.application.useCase.InitializeParticipantTrustUseCase;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.application.useCase.UpgradeTrustLevelUseCase;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import trustAndSafety.domain.repositorys.IdentityVerificationRepository;
import trustAndSafety.domain.repositorys.ParticipantIdentityRepository;
import trustAndSafety.domain.repositorys.ParticipantTrustRepository;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.infrastructure.InMemoryIdentityVerificationRepository;
import trustAndSafety.infrastructure.InMemoryParticipantIdentityRepository;
import trustAndSafety.infrastructure.InMemoryParticipantTrustRepository;

public final class TestApplicationFactory {

    // Infrastructure

    private final InMemoryEventBus eventBus;

    private final IdentityVerificationRepository identityVerificationRepository;
    private final ParticipantIdentityRepository participantIdentityRepository;
    private final ParticipantTrustRepository participantTrustRepository;

    // Use Cases

    private final StartIdentityVerificationUseCase startIdentityVerificationUseCase;
    private final ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase;
    private final InitializeParticipantTrustUseCase initializeParticipantTrustUseCase;
    

    public TestApplicationFactory(Clock fakeClock, IdGenerator fakeIdGenerator, IdentityVerificationProvider fakeIdentityVerificationProvider) {

        // Repositories

        this.identityVerificationRepository =
                new InMemoryIdentityVerificationRepository();

        this.participantIdentityRepository =
                new InMemoryParticipantIdentityRepository();

        this.participantTrustRepository =
                new InMemoryParticipantTrustRepository();

        // Shared

        Clock clock = fakeClock;

        IdGenerator idGenerator = fakeIdGenerator;

        IdentityVerificationProvider provider = fakeIdentityVerificationProvider;

        // EventBus

        this.eventBus = new InMemoryEventBus();

        // Internal UseCases

        CreateParticipantIdentityUseCase createParticipantIdentityUseCase =
                new CreateParticipantIdentityUseCase(
                        participantIdentityRepository,
                        idGenerator);

        UpgradeTrustLevelUseCase upgradeTrustLevelUseCase =
                new UpgradeTrustLevelUseCase(
                        participantTrustRepository);

        // Public UseCases

        this.startIdentityVerificationUseCase =
                new StartIdentityVerificationUseCase(
                        identityVerificationRepository,
                        idGenerator,
                        provider,
                        eventBus);

        this.processProviderVerificationResultUseCase =
                new ProcessProviderVerificationResultUseCase(
                        identityVerificationRepository,
                        clock,
                        eventBus);

        this.initializeParticipantTrustUseCase =
                new InitializeParticipantTrustUseCase(
                        participantTrustRepository,
                idGenerator);

        // Handlers

        eventBus.register(
                IdentityVerificationApproved.class,
                new CreateParticipantIdentityOnVerificationApprovedHandler(
                        createParticipantIdentityUseCase));

        eventBus.register(
                IdentityVerificationApproved.class,
                new UpgradeTrustLevelOnVerificationApprovedHandler(
                        upgradeTrustLevelUseCase));
    }

    // ---------- Use Cases ----------

    public StartIdentityVerificationUseCase startIdentityVerificationUseCase() {
        return startIdentityVerificationUseCase;
    }

    public ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase() {
        return processProviderVerificationResultUseCase;
    }

    public InitializeParticipantTrustUseCase initializeParticipantTrustUseCase() {
        return initializeParticipantTrustUseCase;
    }

    // ---------- Repositories ----------

    public IdentityVerificationRepository identityVerificationRepository() {
        return identityVerificationRepository;
    }

    public ParticipantIdentityRepository participantIdentityRepository() {
        return participantIdentityRepository;
    }

    public ParticipantTrustRepository participantTrustRepository() {
        return participantTrustRepository;
    }

    // ---------- Infrastructure ----------

    public InMemoryEventBus eventBus() {
        return eventBus;
    }

}