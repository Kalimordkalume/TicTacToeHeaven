package kalume.tictactoe.server.application.events;

import kalume.tictactoe.shared.protocol.GameEvent;

/**
 * Interface for components that subscribe to GameEvents.
 */
public interface EventListener {
    void onEvent(GameEvent event);
}
