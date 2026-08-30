package trustAndSafety.infrastructure.didit.mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.ProviderVerificationStatus;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.domain.vo.DocumentNumber;
import trustAndSafety.domain.vo.Nationality;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.dto.DiditIdentityVerification;
import trustAndSafety.infrastructure.controller.dto.DiditVerificationWarning;
import trustAndSafety.infrastructure.didit.dto.DiditDecisionResponse;
import trustAndSafety.infrastructure.didit.dto.DiditFaceMatch;
import trustAndSafety.infrastructure.didit.dto.DiditLivenessCheck;

public final class DiditVerificationResultMapper {

    public ProviderVerificationResult toProviderResult(
            DiditDecisionResponse response) {

        // An identity verification is required to build the internal
        // verification result. Other Didit verification collections are
        // optional and are only inspected for warnings.
        List<DiditIdentityVerification> identityVerifications = Optional.ofNullable(response.idVerifications())
                .orElse(List.of());

        DiditIdentityVerification identityVerification = identityVerifications.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Didit decision does not contain identity verification"));

        ProviderVerificationStatus status = mapStatus(response.status());

        List<RejectionReason> rejectionReasons = mapRejectionReasons(response);

        return new ProviderVerificationResult(
                ProviderReference.of(response.sessionId()),
                status,
                identityVerification.firstName(),
                identityVerification.lastName(),
                mapDateOfBirth(identityVerification.dateOfBirth()),
                mapNationality(identityVerification.nationality()),
                mapDocumentType(identityVerification.documentType()),
                mapDocumentNumber(identityVerification.documentNumber()),
                rejectionReasons);
    }

    private ProviderVerificationStatus mapStatus(
            String status) {

        return switch (status) {
            case "Approved" ->
                ProviderVerificationStatus.APPROVED;

            case "Declined" ->
                ProviderVerificationStatus.REJECTED;

            case "In Review" ->
                ProviderVerificationStatus.IN_REVIEW;

            default ->
                throw new IllegalArgumentException(
                        "Unsupported Didit status: " + status);
        };
    }

    private Nationality mapNationality(
            String nationality) {

        if (nationality == null) {
            return null;
        }

        return Nationality.of(nationality);
    }

    private DocumentType mapDocumentType(
            String documentType) {

        if (documentType == null) {
            return null;
        }

        return switch (documentType) {
            case "Identity Card" ->
                DocumentType.NATIONAL_ID;

            case "Passport" ->
                DocumentType.PASSPORT;

            case "Driver's License" ->
                DocumentType.DRIVER_LICENSE;

            default ->
                throw new IllegalArgumentException(
                        "Unsupported Didit document type: "
                                + documentType);
        };
    }

    private DocumentNumber mapDocumentNumber(
            String documentNumber) {

        if (documentNumber == null) {
            return null;
        }

        return DocumentNumber.of(documentNumber);
    }

    private LocalDate mapDateOfBirth(
            String dateOfBirth) {

        if (dateOfBirth == null) {
            return null;
        }

        return LocalDate.parse(dateOfBirth);
    }

    private RejectionReason mapRejectionReason(
            DiditVerificationWarning warning) {

        return switch (warning.risk()) {
            case "DOCUMENT_EXPIRED" ->
                RejectionReason.DOCUMENT_EXPIRED;

            case "LOW_FACE_MATCH_SIMILARITY" ->
                RejectionReason.FACE_MISMATCH;

            default ->
                RejectionReason.OTHER;
        };
    }

    private List<RejectionReason> mapRejectionReasons(
            DiditDecisionResponse response) {

        List<DiditIdentityVerification> identityVerifications = Optional.ofNullable(response.idVerifications())
                .orElse(List.of());

        List<DiditFaceMatch> faceMatches = Optional.ofNullable(response.faceMatches())
                .orElse(List.of());

        List<DiditLivenessCheck> livenessChecks = Optional.ofNullable(response.livenessChecks())
                .orElse(List.of());

        Stream<DiditVerificationWarning> identityWarnings = identityVerifications.stream()
                .flatMap(verification -> Optional.ofNullable(verification.warnings())
                        .orElse(List.of())
                        .stream());

        Stream<DiditVerificationWarning> faceMatchWarnings = faceMatches.stream()
                .flatMap(faceMatch -> Optional.ofNullable(faceMatch.warnings())
                        .orElse(List.of())
                        .stream());

        Stream<DiditVerificationWarning> livenessWarnings = livenessChecks.stream()
                .flatMap(livenessCheck -> Optional.ofNullable(livenessCheck.warnings())
                        .orElse(List.of())
                        .stream());

        return Stream.of(
                identityWarnings,
                faceMatchWarnings,
                livenessWarnings)
                .flatMap(stream -> stream)
                .map(this::mapRejectionReason)
                .distinct()
                .toList();
    }

    private Stream<DiditVerificationWarning> warningsOf(
            List<DiditVerificationWarning> warnings) {

        return Optional.ofNullable(warnings)
                .orElse(List.of())
                .stream();
    }
}