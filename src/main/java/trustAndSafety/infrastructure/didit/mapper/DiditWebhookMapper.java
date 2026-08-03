package trustAndSafety.infrastructure.didit.mapper;

import java.util.Optional;
import java.util.Set;

import trustAndSafety.application.command.ProcessProviderVerificationResultCommand;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;

public final class DiditWebhookMapper {

    private static final String STATUS_UPDATED = "status.updated";

    private static final Set<String> PROCESSABLE_STATUSES =
            Set.of(
                    "Approved",
                    "Declined",
                    "In Review");

    public Optional<ProcessProviderVerificationResultCommand> toCommand(
            DiditWebhookRequestDto request) {

        if (!STATUS_UPDATED.equals(request.webhookType())) {
            return Optional.empty();
        }

        if (!PROCESSABLE_STATUSES.contains(request.status())) {
            return Optional.empty();
        }

        return Optional.of(
                new ProcessProviderVerificationResultCommand(
                        ProviderReference.of(request.sessionId())));
    }
}

/**
 * Didit envia varios webhook, status.updated, data.updated, session created, entre otros
 * el STATUS_UPDATED = "status.updated" es el que queremos escuchar
 * este webhook llega con varios estados
 * solo queremos mappearlo si es Approved, Declined o In Review
 * por eso si no cumple, retornamos Optional.empty()
 */