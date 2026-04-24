package kalume.tictactoe.server.application;

import kalume.tictactoe.server.application.usecases.UseCase;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.CommandType;
import kalume.tictactoe.shared.protocol.StatusCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CommandDispatcher — Application")
class CommandDispatcherTest {

    private CommandDispatcher dispatcher;
    private SessionId sessionId;

    @BeforeEach
    void setUp() {
        dispatcher = new CommandDispatcher();
        sessionId = SessionId.random();
    }

    @Test
    @DisplayName("Registered command dispatches to handler and returns its response")
    void registeredCommandShouldDispatch() {
        UseCase fakeHandler = (req, sid) -> CommandResponse.ok(Map.of("test", "passed"));
        dispatcher.register(CommandType.LIST_GAMES, fakeHandler);

        CommandRequest request = new CommandRequest(CommandType.LIST_GAMES, Map.of());
        CommandResponse response = dispatcher.dispatch(request, sessionId);

        assertThat(response.getStatus()).isEqualTo(StatusCode.OK);
        assertThat(response.getPayload()).containsEntry("test", "passed");
    }

    @Test
    @DisplayName("Unregistered command returns ERROR response")
    void unregisteredCommandShouldReturnError() {
        CommandRequest request = new CommandRequest(CommandType.MOVE, Map.of());
        CommandResponse response = dispatcher.dispatch(request, sessionId);

        assertThat(response.getStatus()).isEqualTo(StatusCode.ERROR);
        assertThat(response.getPayload().get("error")).contains("No handler");
    }

    @Test
    @DisplayName("Exception in handler is caught and returns ERROR")
    void exceptionInHandlerShouldReturnError() {
        UseCase failingHandler = (req, sid) -> { throw new RuntimeException("Boom!"); };
        dispatcher.register(CommandType.MOVE, failingHandler);

        CommandRequest request = new CommandRequest(CommandType.MOVE, Map.of());
        CommandResponse response = dispatcher.dispatch(request, sessionId);

        assertThat(response.getStatus()).isEqualTo(StatusCode.ERROR);
        assertThat(response.getPayload().get("error")).contains("Boom!");
    }

    @Test
    @DisplayName("Re-registering a handler overwrites the previous one")
    void reRegisterShouldOverwrite() {
        UseCase first = (req, sid) -> CommandResponse.ok(Map.of("version", "1"));
        UseCase second = (req, sid) -> CommandResponse.ok(Map.of("version", "2"));

        dispatcher.register(CommandType.AUTHENTICATE, first);
        dispatcher.register(CommandType.AUTHENTICATE, second);

        CommandRequest request = new CommandRequest(CommandType.AUTHENTICATE, Map.of());
        CommandResponse response = dispatcher.dispatch(request, sessionId);

        assertThat(response.getPayload()).containsEntry("version", "2");
    }
}
