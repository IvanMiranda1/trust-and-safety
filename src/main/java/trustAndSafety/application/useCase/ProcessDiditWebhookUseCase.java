package trustAndSafety.application.useCase;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.ports.out.WebhookInbox;
import trustAndSafety.infrastructure.controller.command.ProcessDiditWebhookCommand;

public class ProcessDiditWebhookUseCase {

    private final WebhookInbox webhookInbox;
    private final ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase;

    public ProcessDiditWebhookUseCase(
            WebhookInbox webhookInbox,
            ProcessProviderVerificationResultUseCase processProviderVerificationResultUseCase) {

        this.webhookInbox = webhookInbox;
        this.processProviderVerificationResultUseCase = processProviderVerificationResultUseCase;
    }

    public void execute(ProcessDiditWebhookCommand command) {

        boolean acquired = webhookInbox.tryAcquire(
                command.eventId());

        if (!acquired) {
            return;
        }

        /*
         * Current limitation:
         *
         * If processing fails after acquiring the webhook event,
         * the event remains in PROCESSING state.
         *
         * A persistent inbox implementation should provide a recovery
         * strategy for failed or stale PROCESSING events, allowing them
         * to be retried safely.
         */
        processProviderVerificationResultUseCase.execute(
                new ProcessProviderVerificationResultCommand(
                        command.providerReference()));

        webhookInbox.markAsProcessed(
                command.eventId());
    }
}