package kalume.tictactoe.server.domain.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for all Aggregate Roots.
 */
public abstract class AggregateRoot {
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected void record(DomainEvent event) {
        if (event != null) {
            domainEvents.add(event);
        }
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> recordedEvents = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return Collections.unmodifiableList(recordedEvents);
    }
}
