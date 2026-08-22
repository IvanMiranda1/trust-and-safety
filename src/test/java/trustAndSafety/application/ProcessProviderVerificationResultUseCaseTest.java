package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import shared.infrastructure.InMemoryEventBus;
import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.ProviderVerificationStatus;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.VerificationStatus;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.domain.vo.VerifiedAt;
import trustAndSafety.infrastructure.inMemory.InMemoryIdentityVerificationRepository;
import shared.infrastructure.adapter.FakeClock;
import shared.infrastructure.adapter.FakeIdentityVerificationProvider;

class ProcessProviderVerificationResultUseCaseTest {

    @Test
    void should_approve_identity_verification() {
        //Arrange

        InMemoryIdentityVerificationRepository repository =
                new InMemoryIdentityVerificationRepository();

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-06-20T10:00:00Z"));

        InMemoryEventBus eventBus =
                new InMemoryEventBus();

        ProviderVerificationResult result =
                new ProviderVerificationResult(

                        ProviderReference.of("didit:req-123"),

                        ProviderVerificationStatus.APPROVED,

                        "Ivo",
                        "De Nazaret",

                        LocalDate.of(1998, 1, 1),

                        Nationality.of("ARG"),

                        DocumentType.NATIONAL_ID,

                        DocumentNumber.of("12345678"),

                        null

                );

        FakeIdentityVerificationProvider provider =
                new FakeIdentityVerificationProvider(

                        ProviderReference.of("didit:req-123"),

                        VerificationUrl.of("https://didit.com"),

                        result);

        ProcessProviderVerificationResultUseCase useCase =
                new ProcessProviderVerificationResultUseCase(
                        repository,
                        clock,
                        eventBus,
                        provider);

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        verification.submit(
                ProviderReference.of("didit:req-123"),
                VerificationUrl.of("https://didit.com"));

        repository.save(verification);

        ProcessProviderVerificationResultCommand command =
                new ProcessProviderVerificationResultCommand(
                        ProviderReference.of("didit:req-123"));

        useCase.execute(command);

        IdentityVerification updated =
                repository.findById(
                        verification.id())
                        .orElseThrow();

        assertEquals(
                VerificationStatus.APPROVED,
                updated.status());

        assertEquals(
                VerifiedAt.of(clock.now()),
                updated.verifiedAt());


        eventBus.publishedEvents()
        .forEach(System.out::println);

        assertEquals(
                1,
                eventBus.publishedEvents().size());

        assertInstanceOf(
                IdentityVerificationApproved.class,
                eventBus.publishedEvents().get(0));
    }
}