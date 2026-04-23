package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;

/**
 * Standard interface for all server-side application logic.
 */
public interface UseCase {
    /**
     * Executes the application logic for the given request within a session context.
     * @param request The command request from the client.
     * @param sessionId The ID of the current session (may be null during initial AUTH).
     * @return The formatted response.
     */
    CommandResponse execute(CommandRequest request, SessionId sessionId);
}
