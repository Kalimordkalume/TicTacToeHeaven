package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.GameEvent;

import java.io.IOException;

/**
 * High-level abstraction for a client connection.
 */
public interface Connection extends AutoCloseable {
    
    /**
     * Receives and parses the next command from the client.
     */
    CommandRequest receive() throws IOException;

    /**
     * Formats and sends a response to the client.
     */
    void send(CommandResponse response);

    /**
     * Formats and sends an asynchronous event (push notification) to the client.
     */
    void sendEvent(GameEvent event);

    /**
     * Checks if the connection is still active.
     */
    boolean isOpen();

    /**
     * Closes the underlying transport channel.
     */
    @Override
    void close() throws IOException;

    /**
     * Returns the remote address for logging purposes.
     */
    String getRemoteAddress();
}
