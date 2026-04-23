package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.server.application.events.EventBus;
import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.server.domain.player.PlayerRepository;
import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.GameEvent;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Use Case responsible for joining an existing game room.
 */
public class JoinGameUseCase implements UseCase {
    private final SessionRepository sessionRepository;
    private final PlayerRepository playerRepository;
    private final GameRoomRepository gameRoomRepository;
    private final EventBus eventBus;

    public JoinGameUseCase(
            SessionRepository sessionRepository,
            PlayerRepository playerRepository,
            GameRoomRepository gameRoomRepository,
            EventBus eventBus) {
        this.sessionRepository = sessionRepository;
        this.playerRepository = playerRepository;
        this.gameRoomRepository = gameRoomRepository;
        this.eventBus = eventBus;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        // 1. Resolve Session and Player
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return CommandResponse.unauthorized("Invalid session");
        }

        PlayerId playerId = session.playerId();
        Player player = playerRepository.findById(playerId).orElse(null);
        if (player == null) {
            // Self-healing: ensure player record exists
            player = Player.createGuest(playerId);
            playerRepository.save(player);
        }

        // 2. Parse roomId
        String roomIdStr = request.getParam("roomId");
        if (roomIdStr == null) {
            return CommandResponse.error("Missing roomId parameter");
        }

        try {
            GameRoomId roomId = GameRoomId.from(roomIdStr);
            
            // 3. Load and Join Room
            GameRoom room = gameRoomRepository.findById(roomId).orElse(null);
            if (room == null) {
                return CommandResponse.error("Game room not found: " + roomIdStr);
            }

            room.join(player);
            gameRoomRepository.save(room);

            // Publish GAME_STARTED event
            eventBus.publish(new GameEvent("GAME_STARTED", Instant.now(), Map.of(
                "roomId", roomId.toString(),
                "player1", room.player1().name().toString(),
                "player2", room.player2().map(p -> p.name().toString()).orElse("Unknown")
            )));

            // 4. Response
            Map<String, String> payload = new HashMap<>();
            payload.put("roomId", room.id().toString());
            payload.put("status", room.status().toString());
            payload.put("message", "Successfully joined the game");

            return CommandResponse.ok(payload);

        } catch (IllegalArgumentException e) {
            return CommandResponse.error("Invalid roomId format");
        } catch (IllegalStateException e) {
            return CommandResponse.error("Cannot join room: " + e.getMessage());
        }
    }
}
