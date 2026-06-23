package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.DocumentNumber;

public class DocumentNumberTest {
    @Test
    void shouldCreateDocumentNumber() {

        DocumentNumber documentNumber = DocumentNumber.of(
                "12345678");

        assertEquals(
                "12345678",
                documentNumber.value());
    }

    @Test
    void shouldTrimDocumentNumber() {

        DocumentNumber documentNumber = DocumentNumber.of(
                " 12345678 ");

        assertEquals(
                "12345678",
                documentNumber.value());
    }

    @Test
    void shouldThrowWhenDocumentNumberIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> DocumentNumber.of(null));
    }

    @Test
    void shouldThrowWhenDocumentNumberIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> DocumentNumber.of(" "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        DocumentNumber first = DocumentNumber.of(
                "12345678");

        DocumentNumber second = DocumentNumber.of(
                "12345678");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        DocumentNumber first = DocumentNumber.of(
                "12345678");

        DocumentNumber second = DocumentNumber.of(
                "87654321");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        DocumentNumber documentNumber = DocumentNumber.of(
                "12345678");

        assertEquals(
                "12345678",
                documentNumber.toString());
    }

}
