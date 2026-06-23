package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.ParticipantTrustId;

public class ParticipantTrustIdTest {
    @Test
    void shouldCreateParticipantTrustId() {

        ParticipantTrustId participantTrustId = ParticipantTrustId.of(
                "trust-1");

        assertEquals(
                "trust-1",
                participantTrustId.value());
    }

    @Test
    void shouldTrimValue() {

        ParticipantTrustId participantTrustId = ParticipantTrustId.of(
                " trust-1 ");

        assertEquals(
                "trust-1",
                participantTrustId.value());
    }

    @Test
    void shouldThrowWhenValueIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> ParticipantTrustId.of(null));
    }

    @Test
    void shouldThrowWhenValueIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ParticipantTrustId.of(" "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        ParticipantTrustId first = ParticipantTrustId.of(
                "trust-1");

        ParticipantTrustId second = ParticipantTrustId.of(
                "trust-1");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        ParticipantTrustId first = ParticipantTrustId.of(
                "trust-1");

        ParticipantTrustId second = ParticipantTrustId.of(
                "trust-2");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        ParticipantTrustId participantTrustId = ParticipantTrustId.of(
                "trust-1");

        assertEquals(
                "trust-1",
                participantTrustId.toString());
    }
}
