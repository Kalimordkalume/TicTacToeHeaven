package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.server.domain.player.PlayerRepository;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * Use Case responsible for creating a new game room.
 */
public class CreateGameUseCase implements UseCase {
    private final SessionRepository sessionRepository;
    private final PlayerRepository playerRepository;
    private final GameRoomRepository gameRoomRepository;

    public CreateGameUseCase(
            SessionRepository sessionRepository,
            PlayerRepository playerRepository,
            GameRoomRepository gameRoomRepository) {
        this.sessionRepository = sessionRepository;
        this.playerRepository = playerRepository;
        this.gameRoomRepository = gameRoomRepository;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        // 1. Resolve Session
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return CommandResponse.unauthorized("Invalid or expired session");
        }

        // 2. Resolve Player
        PlayerId playerId = session.playerId();
        Player player = playerRepository.findById(playerId).orElse(null);
        if (player == null) {
            // Self-healing: if player record is missing but session exists (shouldn't happen with in-memory usually)
            player = Player.createGuest(playerId);
            playerRepository.save(player);
        }

        // 3. Create Game Room
        String name = request.getPayload().get("name");
        GameRoom room = GameRoom.create(player, name);
        gameRoomRepository.save(room);

        // 4. Prepare response
        Map<String, String> payload = new HashMap<>();
        payload.put("roomId", room.id().toString());
        payload.put("status", room.status().toString());

        return CommandResponse.ok(payload);
    }
}
