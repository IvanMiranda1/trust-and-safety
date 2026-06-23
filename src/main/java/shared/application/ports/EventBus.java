package shared.application.ports;

import java.util.List;

import shared.application.events.DomainEvent;

public interface EventBus {

    void publish(List<DomainEvent> events);

}