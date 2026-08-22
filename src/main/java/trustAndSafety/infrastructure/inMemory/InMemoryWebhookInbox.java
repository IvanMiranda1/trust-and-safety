package trustAndSafety.infrastructure.inMemory;

import java.util.concurrent.ConcurrentHashMap;

import trustAndSafety.application.ports.out.WebhookInbox;
import trustAndSafety.application.vo.WebhookEventId;

public class InMemoryWebhookInbox implements WebhookInbox {
    private final ConcurrentHashMap<
            WebhookEventId,
            WebhookProcessingStatus> events =
            new ConcurrentHashMap<>();

    @Override
    public boolean tryAcquire(WebhookEventId eventId) {

        return events.putIfAbsent(
                eventId,
                WebhookProcessingStatus.PROCESSING) == null;
    }

    @Override
    public void markAsProcessed(WebhookEventId eventId) {

        events.put(
                eventId,
                WebhookProcessingStatus.PROCESSED);
    }
}
/**
 * eventId no existe
       │
       │ tryAcquire()
       ↓
    PROCESSING
       │
       │ markAsProcessed()
       ↓
   PROCESSED
 */