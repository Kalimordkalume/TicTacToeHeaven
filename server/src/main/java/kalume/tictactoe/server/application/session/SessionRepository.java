package kalume.tictactoe.server.application.session;

import kalume.tictactoe.shared.domain.SessionId;
import java.util.Collection;
import java.util.Optional;

/**
 * Repository interface for Session persistence.
 */
public interface SessionRepository {
    /**
     * Finds a session by its ID.
     */
    Optional<Session> findById(SessionId id);

    /**
     * Saves or updates a session.
     */
    void save(Session session);

    /**
     * Removes a session.
     */
    void remove(SessionId id);

    /**
     * Returns all active sessions.
     */
    Collection<Session> findAll();
}
