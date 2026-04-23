package kalume.tictactoe.server.application.events;

import kalume.tictactoe.shared.protocol.GameEvent;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Simple in-memory Event Bus for dispatching GameEvents to multiple listeners.
 */
public class EventBus {
    private final Map<String, List<EventListener>> subscribers = new ConcurrentHashMap<>();

    /**
     * Subscribes a listener to a specific event type.
     */
    public void subscribe(String eventType, EventListener listener) {
        subscribers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    /**
     * Publishes an event to all interested subscribers.
     */
    public void publish(GameEvent event) {
        List<EventListener> listeners = subscribers.get(event.type());
        if (listeners != null) {
            listeners.forEach(listener -> listener.onEvent(event));
        }
    }
}
