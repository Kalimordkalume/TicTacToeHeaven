package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.server.application.events.EventBus;
import kalume.tictactoe.server.application.events.EventListener;
import kalume.tictactoe.shared.protocol.GameEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Listens for GameEvents from the application layer and broadcasts them
 * to the connected clients via the ConnectionRegistry.
 */
public class TerminalEventPublisher implements EventListener {
    private static final Logger logger = LoggerFactory.getLogger(TerminalEventPublisher.class);

    private final ConnectionRegistry connectionRegistry;

    public TerminalEventPublisher(EventBus eventBus, ConnectionRegistry connectionRegistry) {
        this.connectionRegistry = connectionRegistry;
        
        // Subscribe to relevant events
        eventBus.subscribe("MOVE_PLAYED", this);
        eventBus.subscribe("GAME_STARTED", this);
        eventBus.subscribe("GAME_FINISHED", this);
        eventBus.subscribe("REMATCH_REQUESTED", this);
    }

    @Override
    public void onEvent(GameEvent event) {
        logger.debug("Dispatching event to clients: {}", event.type());
        
        // Use the connection registry to broadcast the event object.
        // The specific format will be handled by each connection implementation.
        connectionRegistry.broadcast(event);
    }
}
