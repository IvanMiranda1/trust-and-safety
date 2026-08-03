package trustAndSafety.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.aggregate.ParticipantIdentity;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.ParticipantId;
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

        @Test
        void shouldCreateParticipantIdentityWithoutNationality() {

                ParticipantIdentity participantIdentity = ParticipantIdentity.create(
                                ParticipantIdentityId.of("participant-identity-id"),
                                ParticipantId.of("participant-id"),
                                FullName.of("Bruno", "Gonzalez"),
                                DateOfBirth.of(LocalDate.of(2000, 1, 1)),
                                null,
                                DocumentType.DRIVER_LICENSE,
                                DocumentNumber.of("12345678"));

                assertNull(participantIdentity.nationality());
        }
}
