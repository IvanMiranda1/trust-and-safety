package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.FullName;

public class FullNameTest {
    @Test
    void shouldCreateFullName() {

        FullName fullName = FullName.of(
                "Ivo",
                "De Nazaret");

        assertEquals(
                "Ivo",
                fullName.firstName());

        assertEquals(
                "De Nazaret",
                fullName.lastName());
    }

    @Test
    void shouldReturnFullNameValue() {

        FullName fullName = FullName.of(
                "Ivo",
                "De Nazaret");

        assertEquals(
                "Ivo De Nazaret",
                fullName.value());
    }

    @Test
    void shouldTrimFirstNameAndLastName() {

        FullName fullName = FullName.of(
                "  Ivo  ",
                "  De Nazaret  ");

        assertEquals(
                "Ivo",
                fullName.firstName());

        assertEquals(
                "De Nazaret",
                fullName.lastName());
    }

    @Test
    void shouldThrowWhenFirstNameIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> FullName.of(
                        null,
                        "De Nazaret"));
    }

    @Test
    void shouldThrowWhenLastNameIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> FullName.of(
                        "Ivo",
                        null));
    }

    @Test
    void shouldThrowWhenFirstNameIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> FullName.of(
                        " ",
                        "De Nazaret"));
    }

    @Test
    void shouldThrowWhenLastNameIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> FullName.of(
                        "Ivo",
                        " "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        FullName first = FullName.of(
                "Ivo",
                "De Nazaret");

        FullName second = FullName.of(
                "Ivo",
                "De Nazaret");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenFirstNameIsDifferent() {

        FullName first = FullName.of(
                "Ivo",
                "De Nazaret");

        FullName second = FullName.of(
                "Juan",
                "De Nazaret");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldNotBeEqualWhenLastNameIsDifferent() {

        FullName first = FullName.of(
                "Ivo",
                "De Nazaret");

        FullName second = FullName.of(
                "Ivo",
                "Perez");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnFullNameInToString() {

        FullName fullName = FullName.of(
                "Ivo",
                "De Nazaret");

        assertEquals(
                "Ivo De Nazaret",
                fullName.toString());
    }
}
