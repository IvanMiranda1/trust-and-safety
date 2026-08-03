package trustAndSafety.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import trustAndSafety.domain.aggregate.ParticipantIdentity;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantIdentityId;
import trustAndSafety.domain.vo.VerifiedAt;

public class ParticipantIdentityTest {
    @Test
    void shouldCreateParticipantIdentity() {

        ParticipantIdentity participantIdentity = ParticipantIdentity.create(
                ParticipantIdentityId.of("identity-1"),
                ParticipantId.of("participant-1"),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1995, 5, 10)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        assertEquals(
                ParticipantIdentityId.of("identity-1"),
                participantIdentity.id());

        assertEquals(
                ParticipantId.of("participant-1"),
                participantIdentity.participantId());

        assertEquals(
                FullName.of("Ivo", "De Nazaret"),
                participantIdentity.fullName());

        assertEquals(
                DateOfBirth.of(LocalDate.of(1995, 5, 10)),
                participantIdentity.dateOfBirth());

        assertEquals(
                Nationality.of("ARG"),
                participantIdentity.nationality());

        assertEquals(
                DocumentType.NATIONAL_ID,
                participantIdentity.documentType());

        assertEquals(
                DocumentNumber.of("12345678"),
                participantIdentity.documentNumber());
    }

    @Test
    void shouldRenewVerification() {

        ParticipantIdentity participantIdentity = ParticipantIdentity.create(
                ParticipantIdentityId.of("identity-1"),
                ParticipantId.of("participant-1"),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1995, 5, 10)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        VerifiedAt renewedAt = VerifiedAt.of(
                Instant.now().plusSeconds(3600));

        participantIdentity.renew(
                renewedAt);

        assertEquals(
                renewedAt,
                participantIdentity.verifiedAt());
    }

    @Test
    void shouldReplaceIdentityInformation() {

        ParticipantIdentity participantIdentity = ParticipantIdentity.create(
                ParticipantIdentityId.of("identity-1"),
                ParticipantId.of("participant-1"),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1995, 5, 10)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        VerifiedAt newVerifiedAt = VerifiedAt.of(
                Instant.now());

        participantIdentity.replace(
                FullName.of("Juan", "Perez"),
                DateOfBirth.of(LocalDate.of(1990, 1, 1)),
                DocumentType.PASSPORT,
                DocumentNumber.of("AA123456"),
                newVerifiedAt);

        assertEquals(
                FullName.of("Juan", "Perez"),
                participantIdentity.fullName());

        assertEquals(
                DateOfBirth.of(LocalDate.of(1990, 1, 1)),
                participantIdentity.dateOfBirth());

        assertEquals(
                DocumentType.PASSPORT,
                participantIdentity.documentType());

        assertEquals(
                DocumentNumber.of("AA123456"),
                participantIdentity.documentNumber());

        assertEquals(
                newVerifiedAt,
                participantIdentity.verifiedAt());
    }

    @Test
    void shouldKeepParticipantIdAfterReplace() {

        ParticipantIdentity participantIdentity = ParticipantIdentity.create(
                ParticipantIdentityId.of("identity-1"),
                ParticipantId.of("participant-1"),
                FullName.of("Ivo", "De Nazaret"),
                DateOfBirth.of(LocalDate.of(1995, 5, 10)),
                Nationality.of("ARG"),
                DocumentType.NATIONAL_ID,
                DocumentNumber.of("12345678"));

        ParticipantId participantIdBefore = participantIdentity.participantId();

        participantIdentity.replace(
                FullName.of("Juan", "Perez"),
                DateOfBirth.of(LocalDate.of(1990, 1, 1)),
                DocumentType.PASSPORT,
                DocumentNumber.of("AA123456"),
                VerifiedAt.of(Instant.now()));

        assertEquals(
                participantIdBefore,
                participantIdentity.participantId());
    }
}
