package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import shared.infrastructure.InMemoryEventBus;
import shared.infrastructure.adapter.FakeClock;
import shared.infrastructure.adapter.FakeIdentityVerificationProvider;
import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.ProviderVerificationStatus;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.enums.VerificationStatus;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import trustAndSafety.domain.events.IdentityVerificationRejected;
import trustAndSafety.domain.events.IdentityVerificationSentToReview;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.domain.vo.VerifiedAt;
import trustAndSafety.infrastructure.inMemory.InMemoryIdentityVerificationRepository;

class ProcessProviderVerificationResultUseCaseTest {

    @Test
    void should_approve_identity_verification() {

        // Arrange

        InMemoryIdentityVerificationRepository repository =
                new InMemoryIdentityVerificationRepository();

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-06-20T10:00:00Z"));

        InMemoryEventBus eventBus =
                new InMemoryEventBus();

        ProviderReference providerReference =
                ProviderReference.of("didit:req-123");

        ProviderVerificationResult result =
                new ProviderVerificationResult(
                        providerReference,
                        ProviderVerificationStatus.APPROVED,
                        "Ivo",
                        "De Nazaret",
                        LocalDate.of(1998, 1, 1),
                        Nationality.of("ARG"),
                        DocumentType.NATIONAL_ID,
                        DocumentNumber.of("12345678"),
                        null);

        FakeIdentityVerificationProvider provider =
                new FakeIdentityVerificationProvider(
                        providerReference,
                        VerificationUrl.of("https://didit.com"),
                        result);

        ProcessProviderVerificationResultUseCase useCase =
                new ProcessProviderVerificationResultUseCase(
                        repository,
                        clock,
                        eventBus,
                        provider);

        IdentityVerification verification =
                createSubmittedVerification(
                        repository,
                        providerReference);

        ProcessProviderVerificationResultCommand command =
                new ProcessProviderVerificationResultCommand(
                        providerReference);

        // Act

        useCase.execute(command);

        // Assert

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

        assertEquals(
                1,
                eventBus.publishedEvents().size());

        assertInstanceOf(
                IdentityVerificationApproved.class,
                eventBus.publishedEvents().get(0));
    }


    @Test
    void should_reject_identity_verification() {

        // Arrange

        InMemoryIdentityVerificationRepository repository =
                new InMemoryIdentityVerificationRepository();

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-06-20T10:00:00Z"));

        InMemoryEventBus eventBus =
                new InMemoryEventBus();

        ProviderReference providerReference =
                ProviderReference.of("didit:req-123");

        List<RejectionReason> rejectionReasons =
                List.of(
                        RejectionReason.DOCUMENT_INVALID);

        ProviderVerificationResult result =
                new ProviderVerificationResult(
                        providerReference,
                        ProviderVerificationStatus.REJECTED,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        rejectionReasons);

        FakeIdentityVerificationProvider provider =
                new FakeIdentityVerificationProvider(
                        providerReference,
                        VerificationUrl.of("https://didit.com"),
                        result);

        ProcessProviderVerificationResultUseCase useCase =
                new ProcessProviderVerificationResultUseCase(
                        repository,
                        clock,
                        eventBus,
                        provider);

        IdentityVerification verification =
                createSubmittedVerification(
                        repository,
                        providerReference);

        ProcessProviderVerificationResultCommand command =
                new ProcessProviderVerificationResultCommand(
                        providerReference);

        // Act

        useCase.execute(command);

        // Assert

        IdentityVerification updated =
                repository.findById(
                        verification.id())
                        .orElseThrow();

        assertEquals(
                VerificationStatus.REJECTED,
                updated.status());

        assertEquals(
                rejectionReasons,
                updated.rejectionReasons());

        assertEquals(
                1,
                eventBus.publishedEvents().size());

        assertInstanceOf(
                IdentityVerificationRejected.class,
                eventBus.publishedEvents().get(0));
    }


    @Test
    void should_mark_identity_verification_in_review() {

        // Arrange

        InMemoryIdentityVerificationRepository repository =
                new InMemoryIdentityVerificationRepository();

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-06-20T10:00:00Z"));

        InMemoryEventBus eventBus =
                new InMemoryEventBus();

        ProviderReference providerReference =
                ProviderReference.of("didit:req-123");

        List<RejectionReason> reasons =
                List.of(
                        RejectionReason.INCOMPLETE_INFORMATION);

        ProviderVerificationResult result =
                new ProviderVerificationResult(
                        providerReference,
                        ProviderVerificationStatus.IN_REVIEW,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        reasons);

        FakeIdentityVerificationProvider provider =
                new FakeIdentityVerificationProvider(
                        providerReference,
                        VerificationUrl.of("https://didit.com"),
                        result);

        ProcessProviderVerificationResultUseCase useCase =
                new ProcessProviderVerificationResultUseCase(
                        repository,
                        clock,
                        eventBus,
                        provider);

        IdentityVerification verification =
                createSubmittedVerification(
                        repository,
                        providerReference);

        ProcessProviderVerificationResultCommand command =
                new ProcessProviderVerificationResultCommand(
                        providerReference);

        // Act

        useCase.execute(command);

        // Assert

        IdentityVerification updated =
                repository.findById(
                        verification.id())
                        .orElseThrow();

        assertEquals(
                VerificationStatus.IN_REVIEW,
                updated.status());

        assertEquals(
                reasons,
                updated.rejectionReasons());

        assertEquals(
                1,
                eventBus.publishedEvents().size());

        assertInstanceOf(
                IdentityVerificationSentToReview.class,
                eventBus.publishedEvents().get(0));
    }


    @Test
    void should_not_change_identity_verification_when_result_is_expired() {

        // Arrange

        InMemoryIdentityVerificationRepository repository =
                new InMemoryIdentityVerificationRepository();

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-06-20T10:00:00Z"));

        InMemoryEventBus eventBus =
                new InMemoryEventBus();

        ProviderReference providerReference =
                ProviderReference.of("didit:req-123");

        ProviderVerificationResult result =
                new ProviderVerificationResult(
                        providerReference,
                        ProviderVerificationStatus.EXPIRED,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null);

        FakeIdentityVerificationProvider provider =
                new FakeIdentityVerificationProvider(
                        providerReference,
                        VerificationUrl.of("https://didit.com"),
                        result);

        ProcessProviderVerificationResultUseCase useCase =
                new ProcessProviderVerificationResultUseCase(
                        repository,
                        clock,
                        eventBus,
                        provider);

        IdentityVerification verification =
                createSubmittedVerification(
                        repository,
                        providerReference);

        ProcessProviderVerificationResultCommand command =
                new ProcessProviderVerificationResultCommand(
                        providerReference);

        // Act

        useCase.execute(command);

        // Assert

        IdentityVerification updated =
                repository.findById(
                        verification.id())
                        .orElseThrow();

        assertEquals(
                VerificationStatus.SUBMITTED,
                updated.status());

        assertTrue(
                eventBus.publishedEvents().isEmpty());
    }


    @Test
    void should_not_publish_duplicate_event_when_approved_result_is_processed_twice() {

        // Arrange

        InMemoryIdentityVerificationRepository repository =
                new InMemoryIdentityVerificationRepository();

        FakeClock clock =
                new FakeClock(
                        Instant.parse("2026-06-20T10:00:00Z"));

        InMemoryEventBus eventBus =
                new InMemoryEventBus();

        ProviderReference providerReference =
                ProviderReference.of("didit:req-123");

        ProviderVerificationResult result =
                new ProviderVerificationResult(
                        providerReference,
                        ProviderVerificationStatus.APPROVED,
                        "Ivo",
                        "De Nazaret",
                        LocalDate.of(1998, 1, 1),
                        Nationality.of("ARG"),
                        DocumentType.NATIONAL_ID,
                        DocumentNumber.of("12345678"),
                        null);

        FakeIdentityVerificationProvider provider =
                new FakeIdentityVerificationProvider(
                        providerReference,
                        VerificationUrl.of("https://didit.com"),
                        result);

        ProcessProviderVerificationResultUseCase useCase =
                new ProcessProviderVerificationResultUseCase(
                        repository,
                        clock,
                        eventBus,
                        provider);

        createSubmittedVerification(
                repository,
                providerReference);

        ProcessProviderVerificationResultCommand command =
                new ProcessProviderVerificationResultCommand(
                        providerReference);

        // Act

        useCase.execute(command);

        useCase.execute(command);

        // Assert

        IdentityVerification updated =
                repository.findByProviderReference(
                        providerReference)
                .orElseThrow();

        assertEquals(
                VerificationStatus.APPROVED,
                updated.status());

        assertEquals(
                1,
                eventBus.publishedEvents().size());

        assertInstanceOf(
                IdentityVerificationApproved.class,
                eventBus.publishedEvents().get(0));
    }


    private IdentityVerification createSubmittedVerification(
            InMemoryIdentityVerificationRepository repository,
            ProviderReference providerReference) {

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        verification.submit(
                providerReference,
                VerificationUrl.of("https://didit.com"));

        /*
         * submit() registers IdentityVerificationSubmitted.
         * That event belongs to the setup phase of these tests,
         * not to the behavior being tested.
         */
        verification.pullDomainEvents();

        repository.save(verification);

        return verification;
    }
}