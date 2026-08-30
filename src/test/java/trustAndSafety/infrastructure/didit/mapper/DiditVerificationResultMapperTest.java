package trustAndSafety.infrastructure.didit.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import trustAndSafety.application.provider.ProviderVerificationResult;
import trustAndSafety.application.provider.ProviderVerificationStatus;
import trustAndSafety.domain.enums.DocumentType;
import trustAndSafety.domain.enums.RejectionReason;
import trustAndSafety.infrastructure.controller.dto.DiditIdentityVerification;
import trustAndSafety.infrastructure.controller.dto.DiditVerificationWarning;
import trustAndSafety.infrastructure.didit.dto.DiditDecisionResponse;
import trustAndSafety.infrastructure.didit.dto.DiditFaceMatch;
import trustAndSafety.infrastructure.didit.dto.DiditLivenessCheck;

class DiditVerificationResultMapperTest {

    private final DiditVerificationResultMapper mapper =
            new DiditVerificationResultMapper();

    @Test
    void should_map_approved_decision_to_provider_verification_result() {

        // Arrange

        DiditIdentityVerification identityVerification =
                new DiditIdentityVerification(
                        "Approved",
                        "Identity Card",
                        "12345678",
                        "2030-01-01",
                        "Ivo",
                        "De Nazaret",
                        "1998-01-01",
                        "ARG",
                        "ARG",
                        List.of());

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Approved",
                        List.of(identityVerification),
                        List.of(),
                        List.of());

        // Act

        ProviderVerificationResult result =
                mapper.toProviderResult(response);

        // Assert

        assertEquals(
                "session-123",
                result.providerReference().value());

        assertEquals(
                ProviderVerificationStatus.APPROVED,
                result.status());

        assertEquals(
                "Ivo",
                result.firstName());

        assertEquals(
                "De Nazaret",
                result.lastName());

        assertEquals(
                DocumentType.NATIONAL_ID,
                result.documentType());

        assertEquals(
                "12345678",
                result.documentNumber().value());

        assertEquals(
                "ARG",
                result.nationality().value());
    }

    @Test
    void should_map_declined_decision_to_rejected_status() {

        // Arrange

        DiditIdentityVerification identityVerification =
                validIdentityVerification();

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Declined",
                        List.of(identityVerification),
                        List.of(),
                        List.of());

        // Act

        ProviderVerificationResult result =
                mapper.toProviderResult(response);

        // Assert

        assertEquals(
                ProviderVerificationStatus.REJECTED,
                result.status());
    }

    @Test
    void should_map_in_review_decision_to_in_review_status() {

        // Arrange

        DiditIdentityVerification identityVerification =
                validIdentityVerification();

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "In Review",
                        List.of(identityVerification),
                        List.of(),
                        List.of());

        // Act

        ProviderVerificationResult result =
                mapper.toProviderResult(response);

        // Assert

        assertEquals(
                ProviderVerificationStatus.IN_REVIEW,
                result.status());
    }

    @Test
    void should_not_fail_when_optional_verification_collections_are_null() {

        // Arrange

        DiditIdentityVerification identityVerification =
                validIdentityVerification();

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Approved",
                        List.of(identityVerification),
                        null,
                        null);

        // Act

        ProviderVerificationResult result =
                mapper.toProviderResult(response);

        // Assert

        assertEquals(
                ProviderVerificationStatus.APPROVED,
                result.status());

        assertEquals(
                List.of(),
                result.rejectionReasons());
    }

    @Test
    void should_throw_when_identity_verification_is_missing() {

        // Arrange

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Approved",
                        null,
                        List.of(),
                        List.of());

        // Act & Assert

        assertThrows(
                IllegalStateException.class,
                () -> mapper.toProviderResult(response));
    }

    @Test
    void should_not_fail_when_identity_verification_warnings_are_null() {

        // Arrange

        DiditIdentityVerification identityVerification =
                new DiditIdentityVerification(
                        "Approved",
                        "Identity Card",
                        "12345678",
                        "2030-01-01",
                        "Ivo",
                        "De Nazaret",
                        "1998-01-01",
                        "ARG",
                        "ARG",
                        null);

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Approved",
                        List.of(identityVerification),
                        List.of(),
                        List.of());

        // Act

        ProviderVerificationResult result =
                mapper.toProviderResult(response);

        // Assert

        assertEquals(
                List.of(),
                result.rejectionReasons());
    }

    @Test
    void should_collect_and_deduplicate_rejection_reasons_from_all_sources() {

        // Arrange

        DiditVerificationWarning documentExpired =
                new DiditVerificationWarning(
                        "DOCUMENT_EXPIRED");

        DiditVerificationWarning faceMismatch =
                new DiditVerificationWarning(
                        "LOW_FACE_MATCH_SIMILARITY");

        DiditIdentityVerification identityVerification =
                new DiditIdentityVerification(
                        "Declined",
                        "Identity Card",
                        "12345678",
                        "2030-01-01",
                        "Ivo",
                        "De Nazaret",
                        "1998-01-01",
                        "ARG",
                        "ARG",
                        List.of(documentExpired));

        DiditFaceMatch faceMatch =
                new DiditFaceMatch(
                        "face-match-1",
                        "Declined",
                        0.2,
                        List.of(faceMismatch));

        DiditLivenessCheck livenessCheck =
                new DiditLivenessCheck(
                        "liveness-1",
                        "Declined",
                        "SELFIE",
                        0.2,
                        List.of(documentExpired));

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Declined",
                        List.of(identityVerification),
                        List.of(livenessCheck),
                        List.of(faceMatch));

        // Act

        ProviderVerificationResult result =
                mapper.toProviderResult(response);

        // Assert

        assertEquals(
                List.of(
                        RejectionReason.DOCUMENT_EXPIRED,
                        RejectionReason.FACE_MISMATCH),
                result.rejectionReasons());
    }

    @Test
    void should_throw_for_unsupported_didit_status() {

        // Arrange

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Unknown Status",
                        List.of(validIdentityVerification()),
                        List.of(),
                        List.of());

        // Act & Assert

        assertThrows(
                IllegalArgumentException.class,
                () -> mapper.toProviderResult(response));
    }

    @Test
    void should_throw_for_unsupported_document_type() {

        // Arrange

        DiditIdentityVerification identityVerification =
                new DiditIdentityVerification(
                        "Approved",
                        "Unknown Document",
                        "12345678",
                        "2030-01-01",
                        "Ivo",
                        "De Nazaret",
                        "1998-01-01",
                        "ARG",
                        "ARG",
                        List.of());

        DiditDecisionResponse response =
                new DiditDecisionResponse(
                        "session-123",
                        "Approved",
                        List.of(identityVerification),
                        List.of(),
                        List.of());

        // Act & Assert

        assertThrows(
                IllegalArgumentException.class,
                () -> mapper.toProviderResult(response));
    }

    private DiditIdentityVerification validIdentityVerification() {

        return new DiditIdentityVerification(
                "Approved",
                "Identity Card",
                "12345678",
                "2030-01-01",
                "Ivo",
                "De Nazaret",
                "1998-01-01",
                "ARG",
                "ARG",
                List.of());
    }
}