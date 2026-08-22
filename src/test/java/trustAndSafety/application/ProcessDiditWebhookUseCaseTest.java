package trustAndSafety.application;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.ports.out.WebhookInbox;
import trustAndSafety.application.useCase.ProcessDiditWebhookUseCase;
import trustAndSafety.application.useCase.ProcessProviderVerificationResultUseCase;
import trustAndSafety.application.vo.WebhookEventId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.command.ProcessDiditWebhookCommand;

/**
 * Test                                                    Garantía
 * shouldNotProcessWebhookWhenAlreadyAcquired              Si tryAcquire() da false, el procesamiento se corta
 * shouldProcessWebhookWhenSuccessfullyAcquired            Si adquiere el evento, delega y luego marca como procesado
 * shouldNotMarkWebhookAsProcessedWhenProcessingFails      Un procesamiento fallido no se marca como PROCESSED
 * shouldProcessWebhookOnlyOnce                            Dos ejecuciones del mismo evento solo producen un procesamiento efectivo
 */
class ProcessDiditWebhookUseCaseTest {

    private WebhookInbox webhookInbox;

    private ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase;

    private ProcessDiditWebhookUseCase useCase;

    @BeforeEach
    void setUp() {

        webhookInbox = mock(WebhookInbox.class);

        processProviderVerificationResultUseCase = mock(ProcessProviderVerificationResultUseCase.class);

        useCase = new ProcessDiditWebhookUseCase(
                webhookInbox,
                processProviderVerificationResultUseCase);
    }

    @Test
    void shouldNotProcessWebhookWhenAlreadyAcquired() {

        WebhookEventId eventId = WebhookEventId.of("event-1");

        ProviderReference providerReference = ProviderReference.of("session-1");

        ProcessDiditWebhookCommand command = new ProcessDiditWebhookCommand(
                eventId,
                providerReference);

        when(webhookInbox.tryAcquire(eventId))
                .thenReturn(false);

        useCase.execute(command);

        verify(
                processProviderVerificationResultUseCase,
                never())
                .execute(any());

        verify(
                webhookInbox,
                never())
                .markAsProcessed(any());
    }

    @Test
    void shouldProcessWebhookWhenSuccessfullyAcquired() {

        WebhookEventId eventId = WebhookEventId.of("event-1");

        ProviderReference providerReference = ProviderReference.of("session-1");

        ProcessDiditWebhookCommand command = new ProcessDiditWebhookCommand(
                eventId,
                providerReference);

        when(webhookInbox.tryAcquire(eventId))
                .thenReturn(true);

        useCase.execute(command);

        verify(
                processProviderVerificationResultUseCase)
                .execute(
                        new ProcessProviderVerificationResultCommand(
                                providerReference));

        verify(webhookInbox)
                .markAsProcessed(eventId);
    }

    @Test
    void shouldNotMarkWebhookAsProcessedWhenProcessingFails() {

        WebhookEventId eventId = WebhookEventId.of("event-1");

        ProviderReference providerReference = ProviderReference.of("session-1");

        ProcessDiditWebhookCommand command = new ProcessDiditWebhookCommand(
                eventId,
                providerReference);

        when(webhookInbox.tryAcquire(eventId))
                .thenReturn(true);

        doThrow(new RuntimeException("Processing failed"))
                .when(processProviderVerificationResultUseCase)
                .execute(any());

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command));

        verify(webhookInbox, never())
                .markAsProcessed(any());
    }

    @Test
    void shouldProcessWebhookOnlyOnce() {

        WebhookEventId eventId = WebhookEventId.of("event-1");

        ProviderReference providerReference = ProviderReference.of("session-1");

        ProcessDiditWebhookCommand command = new ProcessDiditWebhookCommand(
                eventId,
                providerReference);

        when(webhookInbox.tryAcquire(eventId))
                .thenReturn(true)
                .thenReturn(false);

        useCase.execute(command);
        useCase.execute(command);

        verify(
                processProviderVerificationResultUseCase,
                times(1))
                .execute(
                        new ProcessProviderVerificationResultCommand(
                                providerReference));

        verify(
                webhookInbox,
                times(1))
                .markAsProcessed(eventId);
    }
}
