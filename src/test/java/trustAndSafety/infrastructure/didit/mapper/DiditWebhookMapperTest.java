package trustAndSafety.infrastructure.didit.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import trustAndSafety.application.vo.WebhookEventId;
import trustAndSafety.domain.vo.ProviderReference;
import trustAndSafety.infrastructure.controller.command.ProcessDiditWebhookCommand;
import trustAndSafety.infrastructure.controller.dto.DiditWebhookRequestDto;

/**
 * Probamos esta policy de traducción en infraestructura:
 * 
 * evento relevante + estado procesable
 * → intención de application
 * 
 * cualquier otra combinación
 * → ignorar
 */

class DiditWebhookMapperTest {

    private final DiditWebhookMapper mapper = new DiditWebhookMapper();

    @Test
    void shouldMapProcessableStatusUpdatedWebhookToCommand() {

        DiditWebhookRequestDto request = new DiditWebhookRequestDto(
                "event-1",
                "session-1",
                "Approved",
                "status.updated");

        Optional<ProcessDiditWebhookCommand> result =
                mapper.toCommand(request);

        assertTrue(result.isPresent());

        assertEquals(
                WebhookEventId.of("event-1"),
                result.get().eventId());

        assertEquals(
                ProviderReference.of("session-1"),
                result.get().providerReference());
    }

    @Test
    void shouldMapInReviewStatusUpdatedWebhookToCommand() {

        DiditWebhookRequestDto request = new DiditWebhookRequestDto(
                "event-1",
                "session-1",
                "In Review",
                "status.updated");

        Optional<ProcessDiditWebhookCommand> result =
                mapper.toCommand(request);

        assertTrue(result.isPresent());

        assertEquals(
                WebhookEventId.of("event-1"),
                result.get().eventId());

        assertEquals(
                ProviderReference.of("session-1"),
                result.get().providerReference());
    }

    /**
     * shouldMapInReviewStatusUpdatedWebhookToCommand
     * La intención del test es:
     *
     * status.updated + In Review
     * ↓
     * mapper
     * ↓
     * ProcessDiditWebhookCommand
     *
     * Fijate que no testeamos que IdentityVerification termine en IN_REVIEW acá.
     * Eso corresponde al test de ProcessProviderVerificationResultUseCase.
     */
    @Test
    void shouldIgnoreNonProcessableStatus() {

        DiditWebhookRequestDto request = new DiditWebhookRequestDto(
                "event-1",
                "session-1",
                "In Progress",
                "status.updated");

        Optional<ProcessDiditWebhookCommand> result =
                mapper.toCommand(request);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldIgnoreUnsupportedWebhookType() {

        DiditWebhookRequestDto request = new DiditWebhookRequestDto(
                "event-1",
                "session-1",
                "Approved",
                "data.updated");

        Optional<ProcessDiditWebhookCommand> result =
                mapper.toCommand(request);

        assertTrue(result.isEmpty());
    }
}