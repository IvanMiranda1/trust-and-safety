package trustAndSafety.domain.aggregate;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import shared.domain.AggregateRoot;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.enums.VerificationStatus;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import trustAndSafety.domain.events.IdentityVerificationExpired;
import trustAndSafety.domain.events.IdentityVerificationRejected;
import trustAndSafety.domain.events.IdentityVerificationRenewalRequired;
import trustAndSafety.domain.events.IdentityVerificationSentToReview;
import trustAndSafety.domain.events.IdentityVerificationSubmitted;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.domain.vo.VerificationUrl;
import trustAndSafety.domain.vo.VerifiedAt;

public class IdentityVerification extends AggregateRoot {

    private final IdentityVerificationId id;

    private final ParticipantId participantId;

    private ProviderReference providerReference;

    private VerificationUrl verificationUrl;

    private VerificationStatus status;

    private List<RejectionReason> rejectionReasons = List.of();

    private VerifiedAt verifiedAt;

    private final Instant createdAt;

    private Instant updatedAt;

    private IdentityVerification(
            IdentityVerificationId id,
            ParticipantId participantId,
            Instant createdAt) {

        this.id = Objects.requireNonNull(id);
        this.participantId = Objects.requireNonNull(participantId);

        this.status = VerificationStatus.PENDING;

        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }

    public static IdentityVerification create(
            IdentityVerificationId id,
            ParticipantId participantId) {

        return new IdentityVerification(
                id,
                participantId,
                Instant.now());
    }

    public void submit(
            ProviderReference providerReference,
            VerificationUrl verificationUrl) {

        ensureStatus(VerificationStatus.PENDING);

        this.providerReference = Objects.requireNonNull(providerReference);
        this.verificationUrl = Objects.requireNonNull(verificationUrl);

        this.status = VerificationStatus.SUBMITTED;
        this.updatedAt = Instant.now();

        registerEvent(
                new IdentityVerificationSubmitted(
                        id,
                        participantId));
    }

    public void markInReview(
            List<RejectionReason> reasons) {

        // Idempotent no-op
        if (status == VerificationStatus.IN_REVIEW) {
            return;
        }

        ensureStatus(VerificationStatus.SUBMITTED);

        this.rejectionReasons = List.copyOf(
                Objects.requireNonNull(reasons));

        this.status = VerificationStatus.IN_REVIEW;
        this.updatedAt = Instant.now();

        registerEvent(
                new IdentityVerificationSentToReview(
                        id,
                        participantId,
                        rejectionReasons));
    }

    public void approve(
            VerifiedAt verifiedAt,
            FullName fullName,
            DateOfBirth dateOfBirth,
            Nationality nationality,
            DocumentType documentType,
            DocumentNumber documentNumber) {

        // Idempotent no-op
        if (status == VerificationStatus.APPROVED) {
            return;
        }

        ensureStatus(
                VerificationStatus.SUBMITTED,
                VerificationStatus.IN_REVIEW);

        this.verifiedAt = Objects.requireNonNull(verifiedAt);

        this.status = VerificationStatus.APPROVED;
        this.updatedAt = Instant.now();

        /*
         * IdentityVerification is responsible only for the verification lifecycle.
         *
         * Verified identity data is intentionally not stored in this aggregate.
         * Instead(por lo tanto), it is carried by IdentityVerificationApproved so another
         * component can create or update the participant's identity.
         * 
         * This keeps(mantiene) verification state separate from participant identity data.
         */
        registerEvent(
                new IdentityVerificationApproved(
                        id,
                        participantId,
                        fullName,
                        dateOfBirth,
                        nationality,
                        documentType,
                        documentNumber));
    }

    public void reject(
            List<RejectionReason> rejectionReasons) {

        // Idempotent no-op
        if (status == VerificationStatus.REJECTED) {
            return;
        }

        ensureStatus(
                VerificationStatus.SUBMITTED,
                VerificationStatus.IN_REVIEW);

        this.rejectionReasons = List.copyOf(
                Objects.requireNonNull(rejectionReasons));

        this.status = VerificationStatus.REJECTED;
        this.updatedAt = Instant.now();

        registerEvent(
                new IdentityVerificationRejected(
                        id,
                        participantId,
                        this.rejectionReasons,
                        createdAt));
    }

    public void requireRenewal() {

        ensureStatus(VerificationStatus.APPROVED);

        this.status = VerificationStatus.REQUIRES_RENEWAL;
        this.updatedAt = Instant.now();

        registerEvent(
                new IdentityVerificationRenewalRequired(
                        id,
                        participantId));
    }

    public void expire() {

        if (status != VerificationStatus.APPROVED
                && status != VerificationStatus.REQUIRES_RENEWAL) {

            throw new IllegalStateException(
                    "Only approved verifications can expire");
        }

        this.status = VerificationStatus.EXPIRED;
        this.updatedAt = Instant.now();

        registerEvent(
                new IdentityVerificationExpired(
                        id,
                        participantId));
    }

    private void ensureStatus(
            VerificationStatus... expectedStatuses) {

        for (VerificationStatus expectedStatus : expectedStatuses) {

            if (status == expectedStatus) {
                return;
            }
        }

        throw new IllegalStateException(
                "Expected status %s but was %s"
                        .formatted(
                                List.of(expectedStatuses),
                                status));
    }

    public IdentityVerificationId id() {
        return id;
    }

    public ParticipantId participantId() {
        return participantId;
    }

    public ProviderReference providerReference() {
        return providerReference;
    }

    public VerificationUrl verificationUrl() {
        return verificationUrl;
    }

    public VerificationStatus status() {
        return status;
    }

    public List<RejectionReason> rejectionReasons() {
        return rejectionReasons;
    }

    public VerifiedAt verifiedAt() {
        return verifiedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}

/**
 * Approve(VerifiedAt verified) recibe verified como parametro porque didit es
 * quien procesa y pasa el dato a traves del JSON.
 * Otra ventaja es que los tests se vuelven mas determiniticos
 * 
 */