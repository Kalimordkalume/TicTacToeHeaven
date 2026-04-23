package kalume.tictactoe.server.infrastructure.persistence.inmemory;

import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.shared.domain.SessionId;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe In-Memory implementation of the Session Repository.
 */
public class InMemorySessionRepository implements SessionRepository {
    private final Map<SessionId, Session> sessions = new ConcurrentHashMap<>();

    @Override
    public Optional<Session> findById(SessionId id) {
        return Optional.ofNullable(sessions.get(id));
    }

    @Override
    public void save(Session session) {
        sessions.put(session.sessionId(), session);
    }

    @Override
    public void remove(SessionId id) {
        sessions.remove(id);
    }

    @Override
    public Collection<Session> findAll() {
        return sessions.values();
    }
}
