package trustAndSafety.infrastructure.controller.command;

import trustAndSafety.application.vo.WebhookEventId;
import trustAndSafety.domain.vo.ProviderReference;

public record ProcessDiditWebhookCommand(
        WebhookEventId eventId,
        ProviderReference providerReference) {
}
