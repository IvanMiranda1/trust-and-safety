package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.ParticipantIdentityId;

public class ParticipantIdentityIdTest {

    @Test
    void shouldCreateParticipantIdentityId() {

        ParticipantIdentityId participantIdentityId = ParticipantIdentityId.of(
                "identity-1");

        assertEquals(
                "identity-1",
                participantIdentityId.value());
    }

    @Test
    void shouldTrimValue() {

        ParticipantIdentityId participantIdentityId = ParticipantIdentityId.of(
                " identity-1 ");

        assertEquals(
                "identity-1",
                participantIdentityId.value());
    }

    @Test
    void shouldThrowWhenValueIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> ParticipantIdentityId.of(null));
    }

    @Test
    void shouldThrowWhenValueIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ParticipantIdentityId.of(" "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        ParticipantIdentityId first = ParticipantIdentityId.of(
                "identity-1");

        ParticipantIdentityId second = ParticipantIdentityId.of(
                "identity-1");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        ParticipantIdentityId first = ParticipantIdentityId.of(
                "identity-1");

        ParticipantIdentityId second = ParticipantIdentityId.of(
                "identity-2");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        ParticipantIdentityId participantIdentityId = ParticipantIdentityId.of(
                "identity-1");

        assertEquals(
                "identity-1",
                participantIdentityId.toString());
    }
}
