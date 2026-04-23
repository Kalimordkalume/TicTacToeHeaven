package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.GameEvent;
import java.util.Map;
import java.util.Optional;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry that maintains active connections associated with their SessionId.
 * Used for push notifications.
 */
public class ConnectionRegistry {
    private final Map<SessionId, Connection> connections = new ConcurrentHashMap<>();

    public void register(SessionId sessionId, Connection connection) {
        Connection oldConnection = connections.put(sessionId, connection);
        if (oldConnection != null && oldConnection != connection && oldConnection.isOpen()) {
            try {
                oldConnection.sendEvent(new GameEvent(
                    "SESSION_TAKEN_OVER", 
                    Instant.now(), 
                    Map.of("message", "Su sesiÃ³n ha sido iniciada en otro dispositivo.")
                ));
                oldConnection.close();
            } catch (Exception e) {
                // Silently ignore closure errors for the old connection
            }
        }
    }

    public void unregister(SessionId sessionId) {
        connections.remove(sessionId);
    }

    public Optional<Connection> getConnection(SessionId sessionId) {
        return Optional.ofNullable(connections.get(sessionId));
    }
    
    /**
     * Broadcasts an event to all connected clients.
     */
    public void broadcast(GameEvent event) {
        connections.values().forEach(conn -> {
            if (conn.isOpen()) {
                conn.sendEvent(event);
            }
        });
    }

    /**
     * Sends an event to a specific session.
     */
    public void sendTo(SessionId sessionId, GameEvent event) {
        Connection conn = connections.get(sessionId);
        if (conn != null && conn.isOpen()) {
            conn.sendEvent(event);
        }
    }

    /**
     * Returns the current number of active connections.
     */
    public int size() {
        return connections.size();
    }
}
