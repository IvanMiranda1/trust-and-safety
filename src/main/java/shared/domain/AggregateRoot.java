package shared.domain;

import java.util.ArrayList;
import java.util.List;

import shared.application.events.DomainEvent;

public abstract class AggregateRoot {
    
    private final List<DomainEvent> events = new ArrayList<>();

    protected void registerEvent(DomainEvent event) {
        events.add(event);
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> pulledEvents =
            List.copyOf(events);
        
        events.clear();

        return pulledEvents;
    }

}
