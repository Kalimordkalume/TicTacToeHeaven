package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.server.application.CommandDispatcher;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.RoomStatus;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.CommandType;
import kalume.tictactoe.shared.protocol.StatusCode;
import kalume.tictactoe.shared.protocol.GameEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.Socket;
import java.time.Instant;
import java.util.Map;

/**
 * Handles the communication for a single connected client.
 * Uses the Connection abstraction to remain agnostic to transport details.
 */
public class ClientHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);

    private final Socket socket;
    private final CommandDispatcher dispatcher;
    private final ConnectionRegistry connectionRegistry;
    private final SessionRepository sessionRepository;
    private final GameRoomRepository gameRoomRepository;
    
    private SessionId sessionId;
    private Connection currentConnection;

    public ClientHandler(Socket socket, CommandDispatcher dispatcher, ConnectionRegistry connectionRegistry, 
                        SessionRepository sessionRepository, GameRoomRepository gameRoomRepository) {
        this.socket = socket;
        this.dispatcher = dispatcher;
        this.connectionRegistry = connectionRegistry;
        this.sessionRepository = sessionRepository;
        this.gameRoomRepository = gameRoomRepository;
    }

    @Override
    public void run() {
        try (Connection connection = new TcpConnection(socket)) {
            this.currentConnection = connection;
            while (connection.isOpen()) {
                CommandRequest request;
                try {
                    request = connection.receive();
                } catch (IOException e) {
                    break; // Client disconnected
                }

                if (request == null) {
                    connection.send(CommandResponse.error("Invalid command format"));
                    continue;
                }

                CommandResponse response = dispatcher.dispatch(request, sessionId);
                response.setMessageId(request.getMessageId());
                
                // If it was a successful AUTHENTICATE, we capture the SessionId for this thread
                if (request.getType() == CommandType.AUTHENTICATE && response.getStatus() == StatusCode.OK) {
                    this.sessionId = SessionId.from(response.getPayload().get("sessionId"));
                    connectionRegistry.register(sessionId, connection);
                    
                    if ("RECOVERED".equals(response.getPayload().get("status"))) {
                        connectionRegistry.broadcast(new GameEvent(
                            "PLAYER_RECONNECTED", 
                            Instant.now(), 
                            Map.of("sessionId", sessionId.toString())
                        ));
                    }
                }

                connection.send(response);
            }
        } catch (IOException e) {
            logger.warn("Connection error with {}: {}", socket.getRemoteSocketAddress(), e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        if (sessionId != null) {
            // Check if WE are still the active connection for this session
            boolean isAuthorized = connectionRegistry.getConnection(sessionId)
                .map(conn -> conn == currentConnection)
                .orElse(false);

            if (isAuthorized) {
                sessionRepository.findById(sessionId).ifPresent(session -> {
                    session.setConnected(false);
                    logger.debug("Session {} marked as DISCONNECTED. Starting grace period.", sessionId);
                    
                    // Immediate Cleanup for Waiting Rooms
                    PlayerId pid = PlayerId.from(sessionId.value());
                    gameRoomRepository.findByPlayerId(pid).ifPresent(room -> {
                        if (room.status() == RoomStatus.WAITING_FOR_PLAYER) {
                            gameRoomRepository.delete(room.id());
                            logger.info("Room {} deleted immediately as host {} disconnected while waiting.", room.id(), pid);
                        }
                    });

                    // Broadcast to opponent
                    connectionRegistry.broadcast(new GameEvent(
                        "PLAYER_DISCONNECTED",
                        Instant.now(),
                        Map.of("sessionId", sessionId.toString())
                    ));
                });
                connectionRegistry.unregister(sessionId);
            } else {
                logger.debug("Session {} connection closed (overtaken). Skipping repository cleanup.", sessionId);
            }
        }
        try {
            if (!socket.isClosed()) socket.close();
        } catch (IOException e) {
            // Ignore
        }
    }
}
