package trustAndSafety.domain.aggregate;

import java.time.Instant;
import java.util.Objects;

import trustAndSafety.domain.enums.EvidenceStatus;
import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantTrustId;

public class ParticipantTrust {
    // calcula en nivel de confianza en base a las evidencias propuestas
    private final ParticipantTrustId id;

    private final ParticipantId participantId;

    private TrustLevel trustLevel;

    private EvidenceStatus identityVerificationStatus;

    private EvidenceStatus addressVerificationStatus;

    private EvidenceStatus emailVerificationStatus;

    private EvidenceStatus phoneVerificationStatus;

    private final Instant createdAt;

    private Instant updatedAt;

    private ParticipantTrust(
            ParticipantTrustId id,
            ParticipantId participantId,
            Instant createdAt) {

        this.id = Objects.requireNonNull(id);
        this.participantId = Objects.requireNonNull(participantId);

        this.trustLevel = TrustLevel.UNVERIFIED;

        this.identityVerificationStatus = EvidenceStatus.NOT_PROVIDED;
        this.addressVerificationStatus = EvidenceStatus.NOT_PROVIDED;
        this.emailVerificationStatus = EvidenceStatus.NOT_PROVIDED;
        this.phoneVerificationStatus = EvidenceStatus.NOT_PROVIDED;

        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }

    public static ParticipantTrust create(
            ParticipantTrustId id,
            ParticipantId participantId) {

        return new ParticipantTrust(
                id,
                participantId,
                Instant.now());
    }

    /*
     * Identity
     */

    public void verifyIdentity() {

        identityVerificationStatus = EvidenceStatus.VERIFIED;

        updateTrustState();
    }

    public void rejectIdentity() {

        identityVerificationStatus = EvidenceStatus.REJECTED;

        updateTrustState();
    }

    public void expireIdentity() {

        identityVerificationStatus = EvidenceStatus.EXPIRED;

        updateTrustState();
    }

    public void requireIdentityRenewal() {

        identityVerificationStatus = EvidenceStatus.REQUIRES_RENEWAL;

        updateTrustState();
    }

    /*
     * Address
     */

    public void verifyAddress() {

        addressVerificationStatus = EvidenceStatus.VERIFIED;

        updateTrustState();
    }

    public void rejectAddress() {

        addressVerificationStatus = EvidenceStatus.REJECTED;

        updateTrustState();
    }

    public void expireAddress() {

        addressVerificationStatus = EvidenceStatus.EXPIRED;

        updateTrustState();
    }

    public void requireAddressRenewal() {

        addressVerificationStatus = EvidenceStatus.REQUIRES_RENEWAL;

        updateTrustState();
    }

    /*
     * Email
     */

    public void verifyEmail() {

        emailVerificationStatus = EvidenceStatus.VERIFIED;

        updateTrustState();
    }

    public void rejectEmail() {

        emailVerificationStatus = EvidenceStatus.REJECTED;

        updateTrustState();
    }

    public void expireEmail() {

        emailVerificationStatus = EvidenceStatus.EXPIRED;

        updateTrustState();
    }

    public void requireEmailRenewal() {

        emailVerificationStatus = EvidenceStatus.REQUIRES_RENEWAL;

        updateTrustState();
    }

    /*
     * Phone
     */

    public void verifyPhone() {

        phoneVerificationStatus = EvidenceStatus.VERIFIED;

        updateTrustState();
    }

    public void rejectPhone() {

        phoneVerificationStatus = EvidenceStatus.REJECTED;

        updateTrustState();
    }

    public void expirePhone() {

        phoneVerificationStatus = EvidenceStatus.EXPIRED;

        updateTrustState();
    }

    public void requirePhoneRenewal() {

        phoneVerificationStatus = EvidenceStatus.REQUIRES_RENEWAL;

        updateTrustState();
    }

    /*
     * Trust level
     */

    private void updateTrustState() {

        this.trustLevel = calculateTrustLevel();
        this.updatedAt = Instant.now();
    }

    private TrustLevel calculateTrustLevel() {

        if (!isVerified(identityVerificationStatus)) {
            return TrustLevel.UNVERIFIED;
        }

        if (!isVerified(addressVerificationStatus)) {
            return TrustLevel.VERIFIED;
        }

        if (isVerified(emailVerificationStatus)
                && isVerified(phoneVerificationStatus)) {

            return TrustLevel.PREMIUM;
        }

        return TrustLevel.TRUSTED;
    }

    private boolean isVerified(EvidenceStatus status) {

        return status == EvidenceStatus.VERIFIED;
    }

    /*
     * Getters
     */

    public ParticipantTrustId id() {
        return id;
    }

    public ParticipantId participantId() {
        return participantId;
    }

    public TrustLevel trustLevel() {
        return trustLevel;
    }

    public EvidenceStatus identityVerificationStatus() {
        return identityVerificationStatus;
    }

    public EvidenceStatus addressVerificationStatus() {
        return addressVerificationStatus;
    }

    public EvidenceStatus emailVerificationStatus() {
        return emailVerificationStatus;
    }

    public EvidenceStatus phoneVerificationStatus() {
        return phoneVerificationStatus;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}