package trustAndSafety.domain.aggregate;

import java.time.Instant;
import java.util.Objects;

import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.vo.DateOfBirth;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.FullName;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ParticipantId;
import trustAndSafety.domain.vo.ParticipantIdentityId;
import trustAndSafety.domain.vo.VerifiedAt;

public class ParticipantIdentity {
    private final ParticipantIdentityId id;

    private final ParticipantId participantId;

    private FullName fullName;

    private DateOfBirth dateOfBirth;

    private Nationality nationality;

    private DocumentType documentType;

    private DocumentNumber documentNumber;

    private VerifiedAt verifiedAt;

    private final Instant createdAt;

    private Instant updatedAt;

    private ParticipantIdentity(
            ParticipantIdentityId id,
            ParticipantId participantId,
            FullName fullName,
            DateOfBirth dateOfBirth,
            Nationality nationality,
            DocumentType documentType,
            DocumentNumber documentNumber,
            Instant createdAt) {

        this.id = Objects.requireNonNull(id);
        this.participantId = Objects.requireNonNull(participantId);

        this.fullName = Objects.requireNonNull(fullName);
        this.dateOfBirth = Objects.requireNonNull(dateOfBirth);
        this.nationality = Objects.requireNonNull(nationality);
        this.documentType = Objects.requireNonNull(documentType);
        this.documentNumber = Objects.requireNonNull(documentNumber);

        this.verifiedAt = null;

        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }

    public static ParticipantIdentity create(
            ParticipantIdentityId id,
            ParticipantId participantId,
            FullName fullName,
            DateOfBirth dateOfBirth,
            Nationality nationality,
            DocumentType documentType,
            DocumentNumber documentNumber) {

        return new ParticipantIdentity(
                id,
                participantId,
                fullName,
                dateOfBirth,
                nationality,
                documentType,
                documentNumber,
                Instant.now());
    }

    public void renew(VerifiedAt verifiedAt) {

        this.verifiedAt = Objects.requireNonNull(verifiedAt);

        this.updatedAt = Instant.now();
    }

    public void replace(
            FullName fullName,
            DateOfBirth dateOfBirth,
            DocumentType documentType,
            DocumentNumber documentNumber,
            VerifiedAt verifiedAt) {

        this.fullName = Objects.requireNonNull(fullName);
        this.dateOfBirth = Objects.requireNonNull(dateOfBirth);
        this.documentType = Objects.requireNonNull(documentType);
        this.documentNumber = Objects.requireNonNull(documentNumber);

        this.verifiedAt = Objects.requireNonNull(verifiedAt);

        this.updatedAt = Instant.now();
    }

    //GETTERS
    public ParticipantIdentityId id() {
        return id;
    }
    public ParticipantId participantId() {
        return participantId;
    }
    public FullName fullName() {
        return fullName;
    }
    public DateOfBirth dateOfBirth() {
        return dateOfBirth;
    }
    public Nationality nationality() {
        return nationality;
    }
    public DocumentType documentType() {
        return documentType;
    }
    public DocumentNumber documentNumber() {
        return documentNumber;
    }
    public VerifiedAt verifiedAt() {
        return verifiedAt;
    }
    public Instant createdAt() {
        return createdAt;
    }
    public Instant updatedAt() {
        return updatedAt;
    }

}
