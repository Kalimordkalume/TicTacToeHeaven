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
import kalume.tictactoe.server.domain.MatchRepository;
import kalume.tictactoe.server.domain.MatchResult;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Use Case responsible for processing a player's move on the board.
 */
public class MoveUseCase implements UseCase {
    private final SessionRepository sessionRepository;
    private final GameRoomRepository gameRoomRepository;
    private final MatchRepository matchRepository;
    private final EventBus eventBus;

    public MoveUseCase(
            SessionRepository sessionRepository,
            GameRoomRepository gameRoomRepository,
            MatchRepository matchRepository,
            EventBus eventBus) {
        this.sessionRepository = sessionRepository;
        this.gameRoomRepository = gameRoomRepository;
        this.matchRepository = matchRepository;
        this.eventBus = eventBus;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        // 1. Resolve Session
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return CommandResponse.unauthorized("Invalid session");
        }

        PlayerId playerId = session.playerId();

        // 2. Parse Parameters
        String roomIdStr = request.getParam("roomId");
        String rowStr = request.getParam("row");
        String colStr = request.getParam("col");

        if (roomIdStr == null || rowStr == null || colStr == null) {
            return CommandResponse.error("Missing required parameters: roomId, row, col");
        }

        try {
            GameRoomId roomId = GameRoomId.from(roomIdStr);
            int row = Integer.parseInt(rowStr);
            int col = Integer.parseInt(colStr);

            // 3. Load and Process Move
            GameRoom room = gameRoomRepository.findById(roomId).orElse(null);
            if (room == null) {
                return CommandResponse.error("Game room not found: " + roomIdStr);
            }

            room.onMoveRequest(playerId, row, col);
            gameRoomRepository.save(room);

            // Publish Event to Bus
            eventBus.publish(new GameEvent("MOVE_PLAYED", Instant.now(), Map.of(
                "roomId", roomId.toString(),
                "playerId", playerId.toString(),
                "row", String.valueOf(row),
                "col", String.valueOf(col),
                "symbol", room.game().get().board().getSymbol(row, col).name()
            )));

            if (room.game().isPresent() && room.game().get().isFinished()) {
                eventBus.publish(new GameEvent("GAME_FINISHED", Instant.now(), Map.of(
                    "roomId", roomId.toString(),
                    "winner", room.game().get().status().name()
                )));
                
                // Persistence
                saveMatchResult(room);
            }

            // 4. Response
            Map<String, String> payload = new HashMap<>();
            payload.put("roomId", room.id().toString());
            payload.put("status", room.status().toString());
            
            if (room.game().isPresent()) {
                payload.put("gameStatus", room.game().get().status().toString());
            }

            return CommandResponse.ok(payload);

        } catch (NumberFormatException e) {
            return CommandResponse.error("Invalid coordinates format: must be integers");
        } catch (IllegalArgumentException e) {
            return CommandResponse.error("Invalid format: " + e.getMessage());
        } catch (IllegalStateException e) {
            return CommandResponse.error("Invalid move: " + e.getMessage());
        }
    }

    private void saveMatchResult(GameRoom room) {
        if (room.game().isPresent() && room.player2().isPresent()) {
            MatchResult result = new MatchResult(
                room.id(),
                room.player1(),
                room.player2().get(),
                room.game().get().status(),
                new java.util.ArrayList<>(room.game().get().history()), // Snapshot of history
                Instant.now()
            );
            matchRepository.save(result);
        }
    }
}
