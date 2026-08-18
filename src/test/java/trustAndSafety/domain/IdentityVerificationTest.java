package trustAndSafety.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import shared.application.events.DomainEvent;
import trustAndSafety.domain.aggregate.IdentityVerification;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.enums.VerificationStatus;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.domain.vo.VerifiedAt;
class IdentityVerificationTest {

    /*
     * State transitions
     *
     * PENDING
     *    |
     *    | submit()
     *    v
     * SUBMITTED
     *    |
     *    +---- markInReview() ----> IN_REVIEW
     *    |                            |
     *    |                            +---- approve() ---> APPROVED
     *    |                            |
     *    |                            +---- reject() ----> REJECTED
     *    |
     *    +---- approve() ----------> APPROVED
     *    |
     *    +---- reject() -----------> REJECTED
     *
     * Idempotent operations:
     *
     * APPROVED  + approve()      -> no-op
     * REJECTED  + reject()       -> no-op
     * IN_REVIEW + markInReview() -> no-op
     *
     * Invalid transitions:
     *
     * PENDING  -> approve()
     * PENDING  -> reject()
     * REJECTED -> approve()
     * APPROVED -> reject()
     * APPROVED -> markInReview()
     * REJECTED -> markInReview()
     */

    @Test
    void shouldStartWithPendingStatus() {

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        assertEquals(
                VerificationStatus.PENDING,
                verification.status());
    }

    @Test
    void shouldSubmitVerification() {

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        verification.submit(
                ProviderReference.of("didit:req-123"),
                VerificationUrl.of("http://..."));

        assertEquals(
                VerificationStatus.SUBMITTED,
                verification.status());
    }

    @Test
    void shouldApproveSubmittedVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        VerifiedAt verifiedAt =
                VerifiedAt.of(Instant.now());

        verification.approve(
                verifiedAt,
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        assertEquals(
                VerificationStatus.APPROVED,
                verification.status());

        assertEquals(
                verifiedAt,
                verification.verifiedAt());

        List<DomainEvent> events =
                verification.pullDomainEvents();

        assertEquals(1, events.size());

        assertInstanceOf(
                IdentityVerificationApproved.class,
                events.getFirst());
    }

    @Test
    void shouldApproveVerificationInReview() {

        IdentityVerification verification =
                createVerificationInReview();

        VerifiedAt verifiedAt =
                VerifiedAt.of(Instant.now());

        verification.approve(
                verifiedAt,
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        assertEquals(
                VerificationStatus.APPROVED,
                verification.status());

        assertEquals(
                verifiedAt,
                verification.verifiedAt());

        List<DomainEvent> events =
                verification.pullDomainEvents();

        assertEquals(1, events.size());

        assertInstanceOf(
                IdentityVerificationApproved.class,
                events.getLast());
    }

    @Test
    void shouldRejectSubmittedVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.reject(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertEquals(
                VerificationStatus.REJECTED,
                verification.status());

        assertEquals(
                List.of(RejectionReason.DOCUMENT_EXPIRED),
                verification.rejectionReasons());
    }

    @Test
    void shouldRejectVerificationInReview() {

        IdentityVerification verification =
                createVerificationInReview();

        verification.reject(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertEquals(
                VerificationStatus.REJECTED,
                verification.status());
    }

    @Test
    void shouldMoveSubmittedVerificationToReview() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.markInReview(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertEquals(
                VerificationStatus.IN_REVIEW,
                verification.status());

        assertEquals(
                List.of(RejectionReason.DOCUMENT_EXPIRED),
                verification.rejectionReasons());
    }

    @Test
    void shouldNotChangeStateWhenApprovingAlreadyApprovedVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.approve(
                VerifiedAt.of(Instant.now()),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        verification.pullDomainEvents();

        verification.approve(
                VerifiedAt.of(Instant.now()),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        assertEquals(
                VerificationStatus.APPROVED,
                verification.status());

        assertTrue(
                verification.pullDomainEvents().isEmpty());
    }

    @Test
    void shouldNotChangeStateWhenRejectingAlreadyRejectedVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.reject(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        verification.pullDomainEvents();

        verification.reject(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertEquals(
                VerificationStatus.REJECTED,
                verification.status());

        assertTrue(
                verification.pullDomainEvents().isEmpty());
    }

    @Test
    void shouldNotChangeStateWhenMarkingAlreadyInReviewVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.markInReview(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        verification.pullDomainEvents();

        verification.markInReview(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertEquals(
                VerificationStatus.IN_REVIEW,
                verification.status());

        assertTrue(
                verification.pullDomainEvents().isEmpty());
    }

    @Test
    void shouldThrowWhenApprovingPendingVerification() {

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        assertThrows(
                IllegalStateException.class,
                () -> verification.approve(
                        VerifiedAt.of(Instant.now()),
                        FullName.of("Ivo", "De Nazaret"),
                        DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                        Nationality.of("ARG"),
                        DocumentType.NATIONAL_ID,
                        DocumentNumber.of("12345678")));
    }

    @Test
    void shouldThrowWhenRejectingPendingVerification() {

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        assertThrows(
                IllegalStateException.class,
                () -> verification.reject(
                        List.of(RejectionReason.DOCUMENT_EXPIRED)));
    }

    @Test
    void shouldThrowWhenApprovingRejectedVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.reject(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertThrows(
                IllegalStateException.class,
                () -> verification.approve(
                        VerifiedAt.of(Instant.now()),
                        FullName.of("Ivo", "De Nazaret"),
                        DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                        Nationality.of("ARG"),
                        DocumentType.NATIONAL_ID,
                        DocumentNumber.of("12345678")));
    }

    @Test
    void shouldThrowWhenRejectingApprovedVerification() {

        IdentityVerification verification =
                createApprovedVerification();

        assertThrows(
                IllegalStateException.class,
                () -> verification.reject(
                        List.of(RejectionReason.DOCUMENT_EXPIRED)));
    }

    @Test
    void shouldThrowWhenMovingApprovedVerificationToReview() {

        IdentityVerification verification =
                createApprovedVerification();

        assertThrows(
                IllegalStateException.class,
                () -> verification.markInReview(
                        List.of(RejectionReason.DOCUMENT_EXPIRED)));
    }

    @Test
    void shouldThrowWhenMovingRejectedVerificationToReview() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.reject(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        assertThrows(
                IllegalStateException.class,
                () -> verification.markInReview(
                        List.of(RejectionReason.DOCUMENT_EXPIRED)));
    }

    private IdentityVerification createSubmittedVerification() {

        IdentityVerification verification =
                IdentityVerification.create(
                        IdentityVerificationId.of("verification-1"),
                        ParticipantId.of("participant-1"));

        verification.submit(
                ProviderReference.of("didit:req-123"),
                VerificationUrl.of("http://..."));


        verification.pullDomainEvents();

        return verification;
    }

    private IdentityVerification createVerificationInReview() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.markInReview(
                List.of(RejectionReason.DOCUMENT_EXPIRED));

        verification.pullDomainEvents();

        return verification;
    }

    private IdentityVerification createApprovedVerification() {

        IdentityVerification verification =
                createSubmittedVerification();

        verification.approve(
                VerifiedAt.of(Instant.now()),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        verification.pullDomainEvents();

        return verification;
    }
}