package trustAndSafety.application.ports.out;

import trustAndSafety.application.vo.WebhookEventId;

public interface WebhookInbox {
    
    boolean tryAcquire(WebhookEventId eventId);

    void markAsProcessed(WebhookEventId eventId);
}
