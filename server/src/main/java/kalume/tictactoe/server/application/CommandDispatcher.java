package kalume.tictactoe.server.application;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.CommandType;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.server.application.usecases.UseCase;
import java.util.HashMap;
import java.util.Map;

/**
 * Orchestrator that routes incoming CommandRequests to their corresponding UseCases.
 */
public class CommandDispatcher {
    private final Map<CommandType, UseCase> handlers = new HashMap<>();

    /**
     * Registers a UseCase handler for a specific command type.
     */
    public void register(CommandType type, UseCase useCase) {
        handlers.put(type, useCase);
    }

    /**
     * Dispatches a command to the registered handler.
     */
    public CommandResponse dispatch(CommandRequest request, SessionId sessionId) {
        UseCase handler = handlers.get(request.getType());
        
        if (handler == null) {
            return CommandResponse.error("No handler registered for command: " + request.getType());
        }

        try {
            return handler.execute(request, sessionId);
        } catch (Exception e) {
            return CommandResponse.error("Internal application error: " + e.getMessage());
        }
    }
}
