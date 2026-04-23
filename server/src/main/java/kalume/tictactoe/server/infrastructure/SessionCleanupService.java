package kalume.tictactoe.server.infrastructure;

import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.server.infrastructure.network.ConnectionRegistry;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.RoomStatus;
import kalume.tictactoe.shared.protocol.GameEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;

/**
 * Background service that monitors sessions for timeout.
 */
public class SessionCleanupService implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(SessionCleanupService.class);
    private final SessionRepository sessionRepository;
    private final ConnectionRegistry connectionRegistry;
    private final GameRoomRepository gameRoomRepository;
    private final int graceSeconds;
    private final int cleanupIntervalMs;

    public SessionCleanupService(SessionRepository sessionRepository, ConnectionRegistry connectionRegistry, GameRoomRepository gameRoomRepository) {
        this(sessionRepository, connectionRegistry, gameRoomRepository, 15, 5000);
    }

    public SessionCleanupService(SessionRepository sessionRepository, ConnectionRegistry connectionRegistry, 
                                GameRoomRepository gameRoomRepository, int graceSeconds, int cleanupIntervalMs) {
        this.sessionRepository = sessionRepository;
        this.connectionRegistry = connectionRegistry;
        this.gameRoomRepository = gameRoomRepository;
        this.graceSeconds = graceSeconds;
        this.cleanupIntervalMs = cleanupIntervalMs;
    }

    @Override
    public void run() {
        logger.info("Session Cleanup Service started. Grace period: {}s, check interval: {}ms", graceSeconds, cleanupIntervalMs);
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(cleanupIntervalMs); 
                cleanupTimedOutSessions();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                logger.error("Error during session cleanup: {}", e.getMessage());
            }
        }
    }

    private void cleanupTimedOutSessions() {
        Collection<Session> allSessions = sessionRepository.findAll();
        for (Session session : allSessions) {
            if (session.hasTimedOut(graceSeconds)) {
                logger.info("Session {} timed out after {}s of disconnection. Cleaning up.", 
                    session.sessionId(), graceSeconds);
                
                // Orchestrate Room Cleanup
                PlayerId pid = session.playerId();
                gameRoomRepository.findByPlayerId(pid).ifPresent(room -> {
                    if (room.status() == RoomStatus.WAITING_FOR_PLAYER) {
                        gameRoomRepository.delete(room.id());
                        logger.info("Zombie room {} deleted after host session {} timed out.", room.id(), session.sessionId());
                    } else if (room.status() == RoomStatus.PLAYING) {
                        room.abandon(pid);
                        gameRoomRepository.save(room);
                        logger.info("Active match in room {} forfeited by {} due to session timeout.", room.id(), pid);
                        
                        // Notify opponent
                        room.getOpponentOf(pid).ifPresent(opponentId -> {
                            connectionRegistry.sendTo(kalume.tictactoe.shared.domain.SessionId.from(opponentId.value()), new GameEvent(
                                "PLAYER_ABANDONED",
                                Instant.now(),
                                Map.of(
                                    "roomId", room.id().toString(),
                                    "leaverId", pid.value(),
                                    "message", "Your opponent has disconnected and failed to return."
                                )
                            ));
                        });
                    }
                });

                connectionRegistry.unregister(session.sessionId());
                sessionRepository.remove(session.sessionId());
            }
        }
    }
}
