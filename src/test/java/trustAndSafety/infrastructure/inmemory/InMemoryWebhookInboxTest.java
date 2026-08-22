package trustAndSafety.infrastructure.inmemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import trustAndSafety.application.vo.WebhookEventId;
import trustAndSafety.infrastructure.inMemory.InMemoryWebhookInbox;

public class InMemoryWebhookInboxTest {
    
    @Test
    void shouldAcquireWebhookEvent() {

        InMemoryWebhookInbox inbox =
                new InMemoryWebhookInbox();

        WebhookEventId eventId =
                WebhookEventId.of("event-1");

        assertTrue(
                inbox.tryAcquire(eventId));
    }

    @Test
    void shouldNotAcquireAlreadyAcquiredWebhookEvent() {

        InMemoryWebhookInbox inbox =
                new InMemoryWebhookInbox();

        WebhookEventId eventId =
                WebhookEventId.of("event-1");

        assertTrue(
                inbox.tryAcquire(eventId));

        assertFalse(
                inbox.tryAcquire(eventId));
    }

    @Test
    void shouldAcquireDifferentWebhookEvents() {

        InMemoryWebhookInbox inbox =
                new InMemoryWebhookInbox();

        WebhookEventId firstEvent =
                WebhookEventId.of("event-1");

        WebhookEventId secondEvent =
                WebhookEventId.of("event-2");

        assertTrue(
                inbox.tryAcquire(firstEvent));

        assertTrue(
                inbox.tryAcquire(secondEvent));
    }

    @Test
    void shouldNotAcquireProcessedWebhookEvent() {

        InMemoryWebhookInbox inbox =
                new InMemoryWebhookInbox();

        WebhookEventId eventId =
                WebhookEventId.of("event-1");

        inbox.tryAcquire(eventId);

        inbox.markAsProcessed(eventId);

        assertFalse(
                inbox.tryAcquire(eventId));
    }

    @Test
    void shouldAllowOnlyOneConcurrentAcquisition() throws Exception {

        InMemoryWebhookInbox inbox =
                new InMemoryWebhookInbox();

        WebhookEventId eventId =
                WebhookEventId.of("event-1");

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch start =
                new CountDownLatch(1);

        Future<Boolean> firstAttempt =
                executor.submit(() -> {
                    start.await();
                    return inbox.tryAcquire(eventId);
                });

        Future<Boolean> secondAttempt =
                executor.submit(() -> {
                    start.await();
                    return inbox.tryAcquire(eventId);
                });

        start.countDown();

        boolean firstResult =
                firstAttempt.get();

        boolean secondResult =
                secondAttempt.get();

        executor.shutdown();

        assertEquals(
                1,
                (firstResult ? 1 : 0)
                        + (secondResult ? 1 : 0));
    }
}
