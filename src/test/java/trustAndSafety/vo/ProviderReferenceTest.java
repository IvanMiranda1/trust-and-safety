package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.ProviderReference;

public class ProviderReferenceTest {
    @Test
    void shouldCreateProviderReference() {

        ProviderReference providerReference = ProviderReference.of(
                "didit:req-123");

        assertEquals(
                "didit:req-123",
                providerReference.value());
    }

    @Test
    void shouldTrimValue() {

        ProviderReference providerReference = ProviderReference.of(
                " didit:req-123 ");

        assertEquals(
                "didit:req-123",
                providerReference.value());
    }

    @Test
    void shouldThrowWhenValueIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> ProviderReference.of(null));
    }

    @Test
    void shouldThrowWhenValueIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ProviderReference.of(" "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        ProviderReference first = ProviderReference.of(
                "didit:req-123");

        ProviderReference second = ProviderReference.of(
                "didit:req-123");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        ProviderReference first = ProviderReference.of(
                "didit:req-123");

        ProviderReference second = ProviderReference.of(
                "didit:req-456");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        ProviderReference providerReference = ProviderReference.of(
                "didit:req-123");

        assertEquals(
                "didit:req-123",
                providerReference.toString());
    }

}
