package trustAndSafety.domain.aggregate;

import java.time.Instant;
import java.util.Objects;

import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantTrustId;

public class ParticipantTrust {

    private final ParticipantTrustId id;

    private final ParticipantId participantId;

    private TrustLevel trustLevel;

    private boolean emailVerified;

    private boolean phoneVerified;

    private final Instant createdAt;

    private Instant updatedAt;

    private ParticipantTrust(
            ParticipantTrustId id,
            ParticipantId participantId,
            Instant createdAt) {

        this.id = Objects.requireNonNull(id);
        this.participantId = Objects.requireNonNull(participantId);

        this.trustLevel = TrustLevel.UNVERIFIED;

        this.emailVerified = false;
        this.phoneVerified = false;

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

    public void verifyEmail() {

        if (emailVerified) {
            return;
        }

        this.emailVerified = true;
        this.updatedAt = Instant.now();
    }

    public void verifyPhone() {

        if (phoneVerified) {
            return;
        }

        this.phoneVerified = true;
        this.updatedAt = Instant.now();
    }

    public void upgradeToVerified() {

        ensureCurrentLevel(TrustLevel.UNVERIFIED);

        this.trustLevel = TrustLevel.VERIFIED;
        this.updatedAt = Instant.now();
    }

    public void upgradeToTrusted() {

        ensureCurrentLevel(TrustLevel.VERIFIED);

        this.trustLevel = TrustLevel.TRUSTED;
        this.updatedAt = Instant.now();
    }

    public void upgradeToPremium() {

        ensureCurrentLevel(TrustLevel.TRUSTED);

        this.trustLevel = TrustLevel.PREMIUM;
        this.updatedAt = Instant.now();
    }

    public boolean isHostEligible() {

        return emailVerified
                && phoneVerified
                && trustLevel != TrustLevel.UNVERIFIED;
    }

    private void ensureCurrentLevel(
            TrustLevel expected) {

        if (trustLevel != expected) {

            throw new IllegalStateException(
                    "Expected trust level %s but was %s"
                            .formatted(expected, trustLevel));
        }
    }

    public ParticipantTrustId id() {
        return id;
    }

    public ParticipantId participantId() {
        return participantId;
    }

    public TrustLevel trustLevel() {
        return trustLevel;
    }

    public boolean emailVerified() {
        return emailVerified;
    }

    public boolean phoneVerified() {
        return phoneVerified;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
