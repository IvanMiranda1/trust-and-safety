package trustAndSafety.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        @Test
        void shouldStartWithPendingStatus() {
                IdentityVerification verification = IdentityVerification
                                .create(IdentityVerificationId.of("verification-1"), ParticipantId.of("participant-1"));
                assertEquals(VerificationStatus.PENDING, verification.status());
        }

        @Test
        void shouldSubmitVerification() {
                IdentityVerification verification = IdentityVerification
                                .create(IdentityVerificationId.of("verification-1"), ParticipantId.of("participant-1"));
                verification.submit(ProviderReference.of("didit:req-123"), VerificationUrl.of("http://..."));
                assertEquals(VerificationStatus.SUBMITTED, verification.status());
        }

        @Test
        void shouldMoveToInReview() {
                IdentityVerification verification = createInReviewVerification();
                assertEquals(VerificationStatus.IN_REVIEW, verification.status());
        }

        @Test
        void shouldApproveVerification() {
                IdentityVerification verification = createInReviewVerification();
                VerifiedAt verifiedAt = VerifiedAt.of(Instant.now());
                verification.approve(verifiedAt,
                                FullName.of("Ivo", "De Nazaret"),
                                DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                                Nationality.of("AR"),
                                DocumentType.NATIONAL_ID,
                                DocumentNumber.of("12345678"));
                List<DomainEvent> events = verification.pullDomainEvents();
                assertEquals(1, events.size());
                assertInstanceOf(IdentityVerificationApproved.class, events.getFirst());
                assertEquals(VerificationStatus.APPROVED, verification.status());
                assertEquals(verifiedAt, verification.verifiedAt());
        }

        @Test
        void shouldRejectVerification() {
                IdentityVerification verification = createInReviewVerification();
                verification.reject(RejectionReason.DOCUMENT_INVALID);
                assertEquals(VerificationStatus.REJECTED, verification.status());
                assertEquals(RejectionReason.DOCUMENT_INVALID, verification.rejectionReason());
        }

        @Test
        void shouldExpireApprovedVerification() {
                IdentityVerification verification = createInReviewVerification();
                verification.approve(VerifiedAt.of(Instant.now()), FullName.of("Ivo", "De Nazaret"),
                                DateOfBirth.of(LocalDate.of(1999, 1, 1)), Nationality.of("AR"),
                                DocumentType.NATIONAL_ID, DocumentNumber.of("12345678"));
                verification.expire();
                assertEquals(VerificationStatus.EXPIRED, verification.status());
        }

        @Test
        void shouldThrowWhenApprovingPendingVerification() {
                IdentityVerification verification = IdentityVerification
                                .create(IdentityVerificationId.of("verification-1"), ParticipantId.of("participant-1"));
                assertThrows(IllegalStateException.class, () -> verification.approve(VerifiedAt.of(Instant.now()),
                                FullName.of("Ivo", "De Nazaret"), DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                                Nationality.of("AR"), DocumentType.NATIONAL_ID, DocumentNumber.of("12345678")));
        }

        @Test
        void shouldThrowWhenRejectingPendingVerification() {
                IdentityVerification verification = IdentityVerification
                                .create(IdentityVerificationId.of("verification-1"), ParticipantId.of("participant-1"));
                assertThrows(IllegalStateException.class, () -> verification.reject(RejectionReason.DOCUMENT_INVALID));
        }

        @Test
        void shouldThrowWhenApprovingRejectedVerification() {
                IdentityVerification verification = createInReviewVerification();
                verification.reject(RejectionReason.DOCUMENT_INVALID);
                assertThrows(IllegalStateException.class, () -> verification.approve(VerifiedAt.of(Instant.now()),
                                FullName.of("Ivo", "De Nazaret"), DateOfBirth.of(LocalDate.of(1999, 1, 1)),
                                Nationality.of("AR"), DocumentType.NATIONAL_ID, DocumentNumber.of("12345678")));
        }

        private IdentityVerification createInReviewVerification() {
                IdentityVerification verification = IdentityVerification
                                .create(IdentityVerificationId.of("verification-1"), ParticipantId.of("participant-1"));
                verification.submit(ProviderReference.of("didit:req-123"), VerificationUrl.of("http://..."));
                verification.markInReview();
                return verification;
        }
}