package kalume.tictactoe.server.application.session;

import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.SessionId;

import java.time.Instant;

/**
 * Application Entity representing an active user session.
 * Bridges the technical identity (SessionId) with the domain identity (PlayerId).
 */
public class Session {
    private final SessionId sessionId;
    private final PlayerId playerId;
    private Instant lastSeen;
    private boolean connected;
    private Instant disconnectedAt;

    public Session(SessionId sessionId, PlayerId playerId) {
        if (sessionId == null || playerId == null) {
            throw new IllegalArgumentException("SessionId and PlayerId cannot be null");
        }
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.lastSeen = Instant.now();
        this.connected = true;
    }

    public SessionId sessionId() {
        return sessionId;
    }

    public PlayerId playerId() {
        return playerId;
    }

    public Instant lastSeen() {
        return lastSeen;
    }

    public boolean isConnected() {
        return connected;
    }

    public Instant disconnectedAt() {
        return disconnectedAt;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
        if (!connected) {
            this.disconnectedAt = Instant.now();
        } else {
            this.disconnectedAt = null;
        }
    }

    /**
     * Updates the last seen timestamp to the current time.
     */
    public void touch() {
        this.lastSeen = Instant.now();
    }

    /**
     * Checks if the session should be cleaned up after a period of disconnection.
     */
    public boolean hasTimedOut(int graceSeconds) {
        if (connected) return false;
        return disconnectedAt != null && disconnectedAt.plusSeconds(graceSeconds).isBefore(Instant.now());
    }

    /**
     * Checks if the session has expired based on inactivity (standard TTL).
     */
    public boolean isExpired(int ttlMinutes) {
        return lastSeen.plusSeconds(ttlMinutes * 60L).isBefore(Instant.now());
    }
}
