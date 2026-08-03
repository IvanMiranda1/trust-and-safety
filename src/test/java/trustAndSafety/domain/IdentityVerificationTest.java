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

                IdentityVerification verification = IdentityVerification.create(
                                IdentityVerificationId.of("verification-1"),
                                ParticipantId.of("participant-1"));

                assertEquals(
                                VerificationStatus.PENDING,
                                verification.status());
        }

        @Test
        void shouldSubmitVerification() {

                IdentityVerification verification = IdentityVerification.create(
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
        void shouldApproveVerification() {

                IdentityVerification verification = createSubmittedVerification();

                VerifiedAt verifiedAt = VerifiedAt.of(Instant.now());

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

                List<DomainEvent> events = verification.pullDomainEvents();

                assertEquals(1, events.size());

                assertInstanceOf(
                                IdentityVerificationApproved.class,
                                events.getFirst());
        }

        @Test
        void shouldRejectVerification() {

                IdentityVerification verification = createSubmittedVerification();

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
        void shouldThrowWhenApprovingPendingVerification() {

                IdentityVerification verification = IdentityVerification.create(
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

                IdentityVerification verification = IdentityVerification.create(
                                IdentityVerificationId.of("verification-1"),
                                ParticipantId.of("participant-1"));

                assertThrows(
                                IllegalStateException.class,
                                () -> verification.reject(
                                                List.of(RejectionReason.DOCUMENT_EXPIRED)));
        }

        @Test
        void shouldThrowWhenApprovingRejectedVerification() {

                IdentityVerification verification = createSubmittedVerification();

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

        private IdentityVerification createSubmittedVerification() {

                IdentityVerification verification = IdentityVerification.create(
                                IdentityVerificationId.of("verification-1"),
                                ParticipantId.of("participant-1"));

                verification.submit(
                                ProviderReference.of("didit:req-123"),
                                VerificationUrl.of("http://..."));

                return verification;
        }
}