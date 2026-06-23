package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.vo.IdentityVerificationId;

public class IdentityVerificationIdTest {
    @Test
    void shouldCreateIdentityVerificationId() {

        IdentityVerificationId identityVerificationId = IdentityVerificationId.of(
                "verification-1");

        assertEquals(
                "verification-1",
                identityVerificationId.value());
    }

    @Test
    void shouldTrimValue() {

        IdentityVerificationId identityVerificationId = IdentityVerificationId.of(
                " verification-1 ");

        assertEquals(
                "verification-1",
                identityVerificationId.value());
    }

    @Test
    void shouldThrowWhenValueIsNull() {

        assertThrows(
                NullPointerException.class,
                () -> IdentityVerificationId.of(null));
    }

    @Test
    void shouldThrowWhenValueIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> IdentityVerificationId.of(" "));
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {

        IdentityVerificationId first = IdentityVerificationId.of(
                "verification-1");

        IdentityVerificationId second = IdentityVerificationId.of(
                "verification-1");

        assertEquals(
                first,
                second);

        assertEquals(
                first.hashCode(),
                second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenValuesAreDifferent() {

        IdentityVerificationId first = IdentityVerificationId.of(
                "verification-1");

        IdentityVerificationId second = IdentityVerificationId.of(
                "verification-2");

        assertNotEquals(
                first,
                second);
    }

    @Test
    void shouldReturnValueInToString() {

        IdentityVerificationId identityVerificationId = IdentityVerificationId.of(
                "verification-1");

        assertEquals(
                "verification-1",
                identityVerificationId.toString());
    }
}
