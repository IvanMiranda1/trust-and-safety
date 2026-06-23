package trustAndSafety.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.aggregate.ParticipantTrust;
import trustAndSafety.domain.enums.TrustLevel;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantTrustId;

public class ParticipantTrustTest {

    @Test
    void shouldStartAsUnverified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        assertEquals(
                TrustLevel.UNVERIFIED,
                participantTrust.trustLevel());

        assertFalse(
                participantTrust.emailVerified());

        assertFalse(
                participantTrust.phoneVerified());
    }

    @Test
    void shouldVerifyEmail() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.verifyEmail();

        assertTrue(
                participantTrust.emailVerified());
    }

    @Test
    void shouldVerifyPhone() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.verifyPhone();

        assertTrue(
                participantTrust.phoneVerified());
    }

    @Test
    void shouldUpgradeToVerified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.upgradeToVerified();

        assertEquals(
                TrustLevel.VERIFIED,
                participantTrust.trustLevel());
    }

    @Test
    void shouldThrowWhenUpgradingToVerifiedTwice() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.upgradeToVerified();

        assertThrows(
                IllegalStateException.class,
                participantTrust::upgradeToVerified);
        
    }

    @Test
    void shouldUpgradeToTrusted() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.upgradeToVerified();

        participantTrust.upgradeToTrusted();

        assertEquals(
                TrustLevel.TRUSTED,
                participantTrust.trustLevel());
    }

    @Test
    void shouldUpgradeToPremium() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.upgradeToVerified();

        participantTrust.upgradeToTrusted();

        participantTrust.upgradeToPremium();

        assertEquals(
                TrustLevel.PREMIUM,
                participantTrust.trustLevel());
    }

    @Test
    void shouldThrowWhenUpgradingToTrustedFromUnverified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        assertThrows(
                IllegalStateException.class,
                participantTrust::upgradeToTrusted);
    }

    @Test
    void shouldThrowWhenUpgradingToPremiumFromUnverified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        assertThrows(
                IllegalStateException.class,
                participantTrust::upgradeToPremium);
    }

    @Test
    void shouldBeHostEligible() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.verifyEmail();

        participantTrust.verifyPhone();

        participantTrust.upgradeToVerified();

        assertTrue(
                participantTrust.isHostEligible());
    }

    @Test
    void shouldNotBeHostEligibleWhenEmailIsNotVerified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.verifyPhone();

        participantTrust.upgradeToVerified();

        assertFalse(
                participantTrust.isHostEligible());
    }

    @Test
    void shouldNotBeHostEligibleWhenPhoneIsNotVerified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.verifyEmail();

        participantTrust.upgradeToVerified();

        assertFalse(
                participantTrust.isHostEligible());
    }

    @Test
    void shouldNotBeHostEligibleWhenTrustLevelIsUnverified() {

        ParticipantTrust participantTrust = ParticipantTrust.create(
                ParticipantTrustId.of("trust-1"),
                ParticipantId.of("participant-1"));

        participantTrust.verifyEmail();

        participantTrust.verifyPhone();

        assertFalse(
                participantTrust.isHostEligible());
    }

}
