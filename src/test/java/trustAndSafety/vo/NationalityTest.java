package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.Nationality;

public class NationalityTest {
    @Test
    void shouldCreateNationality() {

        Nationality nationality = Nationality.of(
                "ARG");

        assertEquals(
                "ARG",
                nationality.value());
    }

    @Test
    void shouldNormalizeIsoCode() {

        Nationality nationality = Nationality.of(
                "arG");

        assertEquals(
                "ARG",
                nationality.value());
    }

    @Test
    void shouldTrimIsoCode() {

        Nationality nationality = Nationality.of(
                " arg ");

        assertEquals(
                "ARG",
                nationality.value());
    }

        @Test
        void shouldThrowWhenIsoCodeIsNull() {

                assertThrows(
                        NullPointerException.class,
                        () -> Nationality.of(null));
        }

    @Test
    void shouldThrowWhenIsoCodeHasLessThanTwoCharacters() {

        assertThrows(
                IllegalArgumentException.class,
                () -> Nationality.of("A"));
    }

    @Test
    void shouldThrowWhenIsoCodeHasMoreThanThreeCharacters() {

        assertThrows(
                IllegalArgumentException.class,
                () -> Nationality.of("ARGE"));
    }

    @Test
    void shouldBeEqualWhenIsoCodesAreEqual() {

        Nationality first = Nationality.of(
                "ARG");

        Nationality second = Nationality.of(
                "arG");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenIsoCodesAreDifferent() {

        Nationality first = Nationality.of(
                "ARG");

        Nationality second = Nationality.of(
                "ESP");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnIsoCodeInToString() {

        Nationality nationality = Nationality.of(
                "ARG");

        assertEquals(
                "ARG",
                nationality.toString());
    }
}
