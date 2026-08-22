package trustAndSafety.application.useCase;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.application.ports.out.WebhookInbox;
import trustAndSafety.infrastructure.controller.command.ProcessDiditWebhookCommand;

public class ProcessDiditWebhookUseCase {

    private final WebhookInbox webhookInbox;

    private final ProcessProviderVerificationResultUseCase
            processProviderVerificationResultUseCase;

    public ProcessDiditWebhookUseCase(
            WebhookInbox webhookInbox,
            ProcessProviderVerificationResultUseCase
                    processProviderVerificationResultUseCase) {

        this.webhookInbox = webhookInbox;
        this.processProviderVerificationResultUseCase =
                processProviderVerificationResultUseCase;
    }

    public void execute(ProcessDiditWebhookCommand command) {

        boolean acquired =
                webhookInbox.tryAcquire(
                        command.eventId());

        if (!acquired) {
            return;
        }

        processProviderVerificationResultUseCase.execute(
                new ProcessProviderVerificationResultCommand(
                        command.providerReference()));

        webhookInbox.markAsProcessed(
                command.eventId());
    }
}