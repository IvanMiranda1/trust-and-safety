package trustAndSafety.infrastructure.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import trustAndSafety.application.useCase.ProcessDiditWebhookUseCase;
import trustAndSafety.application.useCase.StartIdentityVerificationUseCase;
import trustAndSafety.application.vo.WebhookEventId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.command.ProcessDiditWebhookCommand;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;
import trustAndSafety.infrastructure.controller.mapper.IdentityVerificationMapper;
import trustAndSafety.infrastructure.didit.mapper.DiditWebhookMapper;
import trustAndSafety.infrastructure.didit.security.DiditWebhookSignatureVerifier;

/**
 * Mockeamos cuando la colaboración entre objetos es lo que queremos verificar.
 * El controller no tiene que demostrar que el caso de uso funciona; eso ya lo
 * probaste. Tiene que demostrar que invoca correctamente al caso de uso.
 */
class IdentityVerificationControllerTest {

	@Test
	void shouldProcessMappedWebhook() throws Exception {

		// Arrange

		StartIdentityVerificationUseCase startUseCase = mock(StartIdentityVerificationUseCase.class);

		ProcessDiditWebhookUseCase processUseCase = mock(ProcessDiditWebhookUseCase.class);

		IdentityVerificationMapper identityVerificationMapper = mock(IdentityVerificationMapper.class);

		DiditWebhookSignatureVerifier signatureVerifier = mock(DiditWebhookSignatureVerifier.class);

		ObjectMapper objectMapper = mock(ObjectMapper.class);

		DiditWebhookMapper diditWebhookMapper = mock(DiditWebhookMapper.class);

		IdentityVerificationController controller = new IdentityVerificationController(
				startUseCase,
				processUseCase,
				identityVerificationMapper,
				signatureVerifier,
				objectMapper,
				diditWebhookMapper);

		String rawBody = """
				{
				  "event_id": "event-1",
				  "session_id": "provider-ref-1",
				  "status": "Approved",
				  "webhook_type": "status.updated"
				}
				""";

		String timestamp = "1720000000";
		String signature = "valid-signature";

		DiditWebhookRequestDto request = mock(DiditWebhookRequestDto.class);

		ProcessDiditWebhookCommand command = new ProcessDiditWebhookCommand(
				WebhookEventId.of("event-1"),
				ProviderReference.of("provider-ref-1"));

		when(objectMapper.readValue(
				rawBody,
				DiditWebhookRequestDto.class))
				.thenReturn(request);

		when(diditWebhookMapper.toCommand(request))
				.thenReturn(Optional.of(command));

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

	@Test
	void shouldIgnoreUnmappedWebhook() throws Exception {

		// Arrange

		StartIdentityVerificationUseCase startUseCase = mock(StartIdentityVerificationUseCase.class);

		ProcessDiditWebhookUseCase processUseCase = mock(ProcessDiditWebhookUseCase.class);

		IdentityVerificationMapper identityVerificationMapper = mock(IdentityVerificationMapper.class);

		DiditWebhookSignatureVerifier signatureVerifier = mock(DiditWebhookSignatureVerifier.class);

		ObjectMapper objectMapper = mock(ObjectMapper.class);

		DiditWebhookMapper diditWebhookMapper = mock(DiditWebhookMapper.class);

		IdentityVerificationController controller = new IdentityVerificationController(
				startUseCase,
				processUseCase,
				identityVerificationMapper,
				signatureVerifier,
				objectMapper,
				diditWebhookMapper);

		String rawBody = """
				{
				  "event_id": "event-1",
				  "session_id": "provider-ref-1",
				  "status": "In Progress",
				  "webhook_type": "status.updated"
				}
				""";

		String timestamp = "1720000000";
		String signature = "valid-signature";

		DiditWebhookRequestDto request = mock(DiditWebhookRequestDto.class);

		when(objectMapper.readValue(
				rawBody,
				DiditWebhookRequestDto.class))
				.thenReturn(request);

		when(diditWebhookMapper.toCommand(request))
				.thenReturn(Optional.empty());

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

		verify(processUseCase, never())
				.execute(any());
	}

	@Test
	void shouldNotProcessWebhookWhenSignatureIsInvalid()
			throws Exception {

		// Arrange

		StartIdentityVerificationUseCase startUseCase = mock(StartIdentityVerificationUseCase.class);

		ProcessDiditWebhookUseCase processUseCase = mock(ProcessDiditWebhookUseCase.class);

		IdentityVerificationMapper identityVerificationMapper = mock(IdentityVerificationMapper.class);

		DiditWebhookSignatureVerifier signatureVerifier = mock(DiditWebhookSignatureVerifier.class);

		ObjectMapper objectMapper = mock(ObjectMapper.class);

		DiditWebhookMapper diditWebhookMapper = mock(DiditWebhookMapper.class);

		IdentityVerificationController controller = new IdentityVerificationController(
				startUseCase,
				processUseCase,
				identityVerificationMapper,
				signatureVerifier,
				objectMapper,
				diditWebhookMapper);

		String rawBody = """
				{
				  "event_id": "event-1",
				  "session_id": "provider-ref-1",
				  "status": "Approved",
				  "webhook_type": "status.updated"
				}
				""";

		String timestamp = "1720000000";
		String signature = "invalid-signature";

		doThrow(new IllegalArgumentException("Invalid signature"))
        .when(signatureVerifier)
        .verify(
                rawBody,
                timestamp,
                signature);

		// Act & Assert

		assertThrows(
				IllegalArgumentException.class,
				() -> controller.webhook(
						rawBody,
						timestamp,
						signature));

		verify(objectMapper, never())
				.readValue(
						rawBody,
						DiditWebhookRequestDto.class);

		verify(diditWebhookMapper, never())
				.toCommand(any());

		verify(processUseCase, never())
				.execute(any());
	}
}