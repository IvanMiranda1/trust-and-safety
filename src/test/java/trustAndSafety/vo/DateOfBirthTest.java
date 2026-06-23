package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.DateOfBirth;

public class DateOfBirthTest {
    @Test
    void shouldCreateDateOfBirth() {

        LocalDate value = LocalDate.of(1995, 5, 10);

        DateOfBirth dateOfBirth = DateOfBirth.of(value);

        assertEquals(
                value,
                dateOfBirth.value());
    }

    @Test
    void shouldAllowTodayDate() {

        LocalDate today = LocalDate.now();

        DateOfBirth dateOfBirth = DateOfBirth.of(today);

        assertEquals(
                today,
                dateOfBirth.value());
    }

    @Test
    void shouldThrowWhenDateIsInFuture() {

        LocalDate tomorrow = LocalDate.now()
                .plusDays(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> DateOfBirth.of(tomorrow));
    }

    @Test
    void shouldThrowWhenDateIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> DateOfBirth.of(null));
    }

    @Test
    void shouldBeEqualWhenDatesAreEqual() {

        DateOfBirth first = DateOfBirth.of(
                LocalDate.of(1995, 5, 10));

        DateOfBirth second = DateOfBirth.of(
                LocalDate.of(1995, 5, 10));

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenDatesAreDifferent() {

        DateOfBirth first = DateOfBirth.of(
                LocalDate.of(1995, 5, 10));

        DateOfBirth second = DateOfBirth.of(
                LocalDate.of(2000, 1, 1));

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnDateAsString() {

        DateOfBirth dateOfBirth = DateOfBirth.of(
                LocalDate.of(1995, 5, 10));

        assertEquals(
                "1995-05-10",
                dateOfBirth.toString());
    }
}
