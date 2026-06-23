package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.ParticipantId;

public class ParticipantIdTest {
    @Test
    void shouldCreateParticipantId() {

        ParticipantId participantId = ParticipantId.of(
                "participant-1");

        assertEquals(
                "participant-1",
                participantId.value());
    }

    @Test
    void shouldTrimValue() {

        ParticipantId participantId = ParticipantId.of(
                " participant-1 ");

        assertEquals(
                "participant-1",
                participantId.value());
    }

    @Test
    void shouldThrowWhenValueIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> ParticipantId.of(null));
    }

    @Test
    void shouldThrowWhenValueIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ParticipantId.of(" "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        ParticipantId first = ParticipantId.of(
                "participant-1");

        ParticipantId second = ParticipantId.of(
                "participant-1");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        ParticipantId first = ParticipantId.of(
                "participant-1");

        ParticipantId second = ParticipantId.of(
                "participant-2");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        ParticipantId participantId = ParticipantId.of(
                "participant-1");

        assertEquals(
                "participant-1",
                participantId.toString());
    }

}
