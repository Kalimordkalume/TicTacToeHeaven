package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.server.application.events.EventBus;
import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.GameEvent;

import java.time.Instant;
import java.util.Map;

/**
 * Use Case responsible for processing rematch requests. 
 * Orchestrates the transition from FINISHED back to PLAYING.
 */
public class RematchUseCase implements UseCase {
    private final SessionRepository sessionRepository;
    private final GameRoomRepository gameRoomRepository;
    private final EventBus eventBus;

    public RematchUseCase(
            SessionRepository sessionRepository,
            GameRoomRepository gameRoomRepository,
            EventBus eventBus) {
        this.sessionRepository = sessionRepository;
        this.gameRoomRepository = gameRoomRepository;
        this.eventBus = eventBus;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return CommandResponse.unauthorized("Invalid session");
        }

        String roomIdStr = request.getParam("roomId");
        if (roomIdStr == null) {
            return CommandResponse.error("Missing required parameter: roomId");
        }

        try {
            GameRoomId roomId = GameRoomId.from(roomIdStr);
            GameRoom room = gameRoomRepository.findById(roomId).orElse(null);
            if (room == null) {
                return CommandResponse.error("Room not found: " + roomIdStr);
            }

            PlayerId playerId = session.playerId();
            boolean restarted = room.requestRematch(playerId);
            gameRoomRepository.save(room);

            if (restarted) {
                // Game actually restarted, broadcast start event (re-uses existing names)
                eventBus.publish(new GameEvent("GAME_STARTED", Instant.now(), Map.of(
                    "roomId", roomId.toString(),
                    "player1", room.player1().name().toString(),
                    "player2", room.player2().map(p -> p.name().toString()).orElse("Unknown")
                )));
            } else {
                // Just one player requested it, notify the other
                eventBus.publish(new GameEvent("REMATCH_REQUESTED", Instant.now(), Map.of(
                    "roomId", roomId.toString(),
                    "playerId", playerId.toString()
                )));
            }

            return CommandResponse.ok();

        } catch (IllegalArgumentException e) {
            return CommandResponse.error("Invalid roomId format");
        } catch (IllegalStateException e) {
            return CommandResponse.error(e.getMessage());
        }
    }
}
