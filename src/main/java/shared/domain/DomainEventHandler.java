package shared.domain;

import shared.application.events.DomainEvent;

public interface DomainEventHandler<T extends DomainEvent> {
    void handle(T event);
}
