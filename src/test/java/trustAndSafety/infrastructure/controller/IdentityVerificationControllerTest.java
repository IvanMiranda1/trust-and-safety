package trustAndSafety.infrastructure.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.fasterxml.jackson.databind.ObjectMapper;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;
import trustAndSafety.infrastructure.controller.mapper.IdentityVerificationMapper;
import trustAndSafety.infrastructure.didit.security.DiditWebhookSignatureVerifier;
import trustAndSafety.infrastructure.didit.mapper.DiditWebhookMapper;

/**
 * Mockeamos cuando la colaboración entre objetos es lo que queremos verificar.
 * El controller no tiene que demostrar que el caso de uso funciona; eso ya lo
 * probaste. Tiene que demostrar que invoca correctamente al caso de uso.
 */
class IdentityVerificationControllerTest {

    @Test
    void shouldProcessApprovedWebhook() throws Exception {

        // Arrange

        StartIdentityVerificationUseCase startUseCase = Mockito.mock(StartIdentityVerificationUseCase.class);

        ProcessProviderVerificationResultUseCase processUseCase = Mockito
                .mock(ProcessProviderVerificationResultUseCase.class);

        IdentityVerificationMapper identityVerificationMapper = Mockito.mock(IdentityVerificationMapper.class);

        DiditWebhookSignatureVerifier signatureVerifier = Mockito.mock(DiditWebhookSignatureVerifier.class);

        ObjectMapper objectMapper = Mockito.mock(ObjectMapper.class);

        DiditWebhookMapper diditWebhookMapper = Mockito.mock(DiditWebhookMapper.class);

        IdentityVerificationController controller = new IdentityVerificationController(
                startUseCase,
                processUseCase,
                identityVerificationMapper,
                signatureVerifier,
                objectMapper,
                diditWebhookMapper);

        String rawBody = """
                {
                  "session_id": "provider-ref-1",
                  "status": "Approved"
                }
                """;

        String timestamp = "1720000000";
        String signature = "valid-signature";

        DiditWebhookRequestDto request = Mockito.mock(DiditWebhookRequestDto.class);

        ProcessProviderVerificationResultCommand command = new ProcessProviderVerificationResultCommand(
                trustAndSafety.domain.vo.ProviderReference.of(
                        "provider-ref-1"));

        doNothing().when(signatureVerifier)
                .verify(rawBody, timestamp, signature);

        when(objectMapper.readValue(
                rawBody,
                DiditWebhookRequestDto.class))
                .thenReturn(request);

        when(diditWebhookMapper.toCommand(request))
                .thenReturn(Optional.of(command));

        doNothing().when(processUseCase)
                .execute(command);

        // Act

        controller.webhook(
                rawBody,
                timestamp,
                signature);

        // Assert

        verify(signatureVerifier)
                .verify(rawBody, timestamp, signature);

        verify(objectMapper)
                .readValue(
                        rawBody,
                        DiditWebhookRequestDto.class);

        verify(diditWebhookMapper)
                .toCommand(request);

        verify(processUseCase)
                .execute(command);
    }
}
