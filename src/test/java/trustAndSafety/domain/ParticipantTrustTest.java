package trustAndSafety.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.enums.EvidenceStatus;
import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantTrustId;

public class ParticipantTrustTest {

    private final ParticipantTrustId participantTrustId = ParticipantTrustId.of("trust-123");

    private final ParticipantId participantId = ParticipantId.of("participant-123");

    @Test
    void shouldCreateAsUnverified() {
        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        assertEquals(
                TrustLevel.UNVERIFIED,
                trust.trustLevel());

        assertEquals(
                EvidenceStatus.NOT_PROVIDED,
                trust.identityVerificationStatus());

        assertEquals(
                EvidenceStatus.NOT_PROVIDED,
                trust.addressVerificationStatus());

        assertEquals(
                EvidenceStatus.NOT_PROVIDED,
                trust.emailVerificationStatus());

        assertEquals(
                EvidenceStatus.NOT_PROVIDED,
                trust.phoneVerificationStatus());
    }

    @Test
    void shouldBecomeVerifiedWhenIdentityIsVerified() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyIdentity();

        assertEquals(
                EvidenceStatus.VERIFIED,
                trust.identityVerificationStatus());

        assertEquals(
                TrustLevel.VERIFIED,
                trust.trustLevel());
    }

    @Test
    void shouldBecomeTrustedWhenIdentityAndAddressAreVerified() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyIdentity();
        trust.verifyAddress();

        assertEquals(
                TrustLevel.TRUSTED,
                trust.trustLevel());
    }

    @Test
    void shouldBecomePremiumWhenAllEvidencesAreVerified() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyIdentity();
        trust.verifyAddress();
        trust.verifyEmail();
        trust.verifyPhone();

        assertEquals(
                TrustLevel.PREMIUM,
                trust.trustLevel());
    }

    @Test
    void shouldBecomeTrustedWhenPhoneExpires() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyIdentity();
        trust.verifyAddress();
        trust.verifyEmail();
        trust.verifyPhone();

        trust.expirePhone();

        assertEquals(
                EvidenceStatus.EXPIRED,
                trust.phoneVerificationStatus());

        assertEquals(
                TrustLevel.TRUSTED,
                trust.trustLevel());
    }

    @Test
    void shouldBecomeUnverifiedWhenIdentityIsRejected() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyIdentity();
        trust.verifyAddress();

        trust.rejectIdentity();

        assertEquals(
                EvidenceStatus.REJECTED,
                trust.identityVerificationStatus());

        assertEquals(
                TrustLevel.UNVERIFIED,
                trust.trustLevel());
    }

    @Test
    void shouldBecomeUnverifiedWhenIdentityRequiresRenewal() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyIdentity();
        trust.verifyAddress();

        trust.requireIdentityRenewal();

        assertEquals(
                EvidenceStatus.REQUIRES_RENEWAL,
                trust.identityVerificationStatus());

        assertEquals(
                TrustLevel.UNVERIFIED,
                trust.trustLevel());
    }

    @Test
    void shouldRemainUnverifiedWhenOnlyEmailAndPhoneAreVerified() {

        ParticipantTrust trust = ParticipantTrust.create(
                participantTrustId,
                participantId);

        trust.verifyEmail();
        trust.verifyPhone();

        assertEquals(
                TrustLevel.UNVERIFIED,
                trust.trustLevel());
    }
}
