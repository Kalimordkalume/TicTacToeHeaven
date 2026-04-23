package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.shared.domain.RoomStatus;
import kalume.tictactoe.shared.domain.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import kalume.tictactoe.server.domain.MatchRepository;
import kalume.tictactoe.server.domain.MatchResult;
import kalume.tictactoe.server.infrastructure.network.ConnectionRegistry;
import kalume.tictactoe.shared.protocol.GameEvent;
import java.time.Instant;
import java.util.Map;

import java.util.Optional;

/**
 * Use Case responsible for handling a player's intentional departure from a room.
 */
public class LeaveGameUseCase implements UseCase {
    private static final Logger logger = LoggerFactory.getLogger(LeaveGameUseCase.class);
    private final GameRoomRepository repository;
    private final MatchRepository matchRepository;
    private final ConnectionRegistry connectionRegistry;

    public LeaveGameUseCase(GameRoomRepository repository, MatchRepository matchRepository, ConnectionRegistry connectionRegistry) {
        this.repository = repository;
        this.matchRepository = matchRepository;
        this.connectionRegistry = connectionRegistry;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        String roomIdStr = request.getPayload().get("roomId");
        if (roomIdStr == null || roomIdStr.isBlank()) {
            return CommandResponse.error("Missing roomId");
        }

        GameRoomId roomId = GameRoomId.from(roomIdStr);
        Optional<GameRoom> roomOpt = repository.findById(roomId);

        if (roomOpt.isEmpty()) {
            return CommandResponse.error("Room not found: " + roomIdStr);
        }

        GameRoom room = roomOpt.get();
        RoomStatus statusBefore = room.status();
        
        // We assume the player leaving is the one associated with the current session
        PlayerId leaverId = PlayerId.from(sessionId.value()); 

        room.abandon(leaverId);

        if (statusBefore == RoomStatus.WAITING_FOR_PLAYER) {
            // If we were waiting for someone, just delete the room as the host left
            repository.delete(roomId);
            logger.info("Room {} deleted as host {} left while waiting.", roomIdStr, leaverId);
        } else {
            // Identify opponent before abandonment effect if needed, or after if room persists
            Optional<PlayerId> opponentIdOpt = room.getOpponentOf(leaverId);
            
            // If game was playing or finished, just save the status change (and side effects/events)
            room.abandon(leaverId);
            repository.save(room);
            logger.info("Player {} abandoned room {}. Match forfeited.", leaverId, roomIdStr);
            
            // Notify opponent if they exist and are connected
            opponentIdOpt.ifPresent(opponentId -> {
                connectionRegistry.sendTo(SessionId.from(opponentId.value()), new GameEvent(
                    "PLAYER_ABANDONED",
                    Instant.now(),
                    Map.of(
                        "roomId", roomIdStr,
                        "leaverId", leaverId.value(),
                        "message", "Your opponent has left the room."
                    )
                ));
            });

            if (statusBefore == RoomStatus.PLAYING) {
                saveMatchResult(room);
            }
        }

        return CommandResponse.ok();
    }

    private void saveMatchResult(GameRoom room) {
        if (room.game().isPresent() && room.player2().isPresent()) {
            MatchResult result = new MatchResult(
                room.id(),
                room.player1(),
                room.player2().get(),
                room.game().get().status(),
                new java.util.ArrayList<>(room.game().get().history()),
                Instant.now()
            );
            matchRepository.save(result);
        }
    }
}
