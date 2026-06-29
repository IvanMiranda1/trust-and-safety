package shared.infrastructure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import shared.application.events.DomainEvent;
import shared.application.ports.EventBus;
import shared.domain.DomainEventHandler;

public class InMemoryEventBus implements EventBus {

    private final List<DomainEvent> publishedEvents = new ArrayList<>();
    private final Map<Class<? extends DomainEvent>, List<DomainEventHandler<?>>> handlers = new HashMap<>();

    @Override
    public void publish(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            publishedEvents.add(event);
            dispatch(event);
        }
        publishedEvents.addAll(events);
    }

    public <T extends DomainEvent> void register(Class<T> eventType, DomainEventHandler<T> handler) {
        handlers
                .computeIfAbsent(eventType,
                        ignored -> new ArrayList<>())
                .add(handler);
    }

    private void dispatch(DomainEvent event) {
        // Busca handlers registrados para este tipo
        List<DomainEventHandler<?>> registered = handlers.getOrDefault(
                event.getClass(),
                List.of());

        for (DomainEventHandler<?> handler : registered) {
            @SuppressWarnings("unchecked")
            DomainEventHandler<DomainEvent> typed = (DomainEventHandler<DomainEvent>) handler;

            typed.handle(event);
        }
    }

    public List<DomainEvent> publishedEvents() {

        return List.copyOf(publishedEvents);
    }

}
/**
 * Dispatch(event):
 * Paso 1
 * Busca handlers registrados para es ese tipo de event
 * devuelve [createIdentityHandler, upgradeTrustHandler] para IdentityVerificationApproved
 * 
 * Paso 2
 * Recorre la lista y ejecuta el metodo de cada handler
 */