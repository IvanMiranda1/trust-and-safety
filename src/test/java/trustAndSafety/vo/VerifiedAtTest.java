package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.VerifiedAt;

public class VerifiedAtTest {
    @Test
    void shouldCreateVerifiedAt() {

        Instant instant = Instant.parse(
                "2026-06-17T15:32:48Z");

        VerifiedAt verifiedAt = VerifiedAt.of(
                instant);

        assertEquals(
                instant,
                verifiedAt.value());
    }

    @Test
    void shouldThrowWhenValueIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> VerifiedAt.of(
                        null));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        VerifiedAt first = VerifiedAt.of(
                Instant.parse(
                        "2026-06-17T15:32:48Z"));

        VerifiedAt second = VerifiedAt.of(
                Instant.parse(
                        "2026-06-17T15:32:48Z"));

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        VerifiedAt first = VerifiedAt.of(
                Instant.parse(
                        "2026-06-17T15:32:48Z"));

        VerifiedAt second = VerifiedAt.of(
                Instant.parse(
                        "2026-06-17T15:32:49Z"));

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        VerifiedAt verifiedAt = VerifiedAt.of(
                Instant.parse(
                        "2026-06-17T15:32:48Z"));

        assertEquals(
                "2026-06-17T15:32:48Z",
                verifiedAt.toString());
    }
}
