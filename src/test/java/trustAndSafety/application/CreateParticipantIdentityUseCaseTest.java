package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import trustAndSafety.application.useCase.CreateParticipantIdentityUseCase;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.events.IdentityVerificationApproved;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.IdentityVerificationId;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantIdentityId;
import trustAndSafety.infrastructure.InMemoryParticipantIdentityRepository;
import trustAndSafety.shared.infrastructure.adapter.FakeIdGenerator;

public class CreateParticipantIdentityUseCaseTest {

    @Test
    void shouldCreateParticipantIdentity() {

        InMemoryParticipantIdentityRepository repository = new InMemoryParticipantIdentityRepository();

        FakeIdGenerator idGenerator = new FakeIdGenerator("id-1");

        CreateParticipantIdentityUseCase useCase = new CreateParticipantIdentityUseCase(
                repository,
                idGenerator);

        IdentityVerificationApproved event = new IdentityVerificationApproved(

                IdentityVerificationId.of("verification-1"),

                ParticipantId.of("participant-1"),

                FullName.of(
                        "Ivo",
                        "De Nazaret"),

                DateOfBirth.of(
                        LocalDate.of(1998, 1, 1)),

                Nationality.of(
                        "AR"),

                DocumentType.NATIONAL_ID,

                DocumentNumber.of(
                        "12345678")

        );

        useCase.execute(event);

        assertTrue(
                repository.findByParticipantId(
                        ParticipantId.of("participant-1"))
                        .isPresent());

        var participantIdentity = repository.findByParticipantId(
                ParticipantId.of("participant-1"))
                .orElseThrow();

        assertEquals(
                ParticipantIdentityId.of("id-1"),
                participantIdentity.id());

        assertEquals(
                FullName.of(
                        "Ivo",
                        "De Nazaret"),
                participantIdentity.fullName());

        assertEquals(
                DateOfBirth.of(
                        LocalDate.of(1998, 1, 1)),
                participantIdentity.dateOfBirth());

        assertEquals(
                Nationality.of("AR"),
                participantIdentity.nationality());

        assertEquals(
                DocumentType.NATIONAL_ID,
                participantIdentity.documentType());

        assertEquals(
                DocumentNumber.of("12345678"),
                participantIdentity.documentNumber());

    }

}