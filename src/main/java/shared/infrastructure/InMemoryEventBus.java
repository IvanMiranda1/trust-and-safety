package shared.infrastructure;

import java.util.ArrayList;
import java.util.List;

import shared.application.events.DomainEvent;
import shared.application.ports.EventBus;

public class InMemoryEventBus implements EventBus {

    private final List<DomainEvent> publishedEvents = new ArrayList<>();

    @Override
    public void publish(List<DomainEvent> events) {

        publishedEvents.addAll(events);
    }

    public List<DomainEvent> publishedEvents() {

        return List.copyOf(publishedEvents);
    }

}
