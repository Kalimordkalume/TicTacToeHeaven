package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * Use Case responsible for updating the name of an existing game room.
 */
public class UpdateRoomNameUseCase implements UseCase {
    private final SessionRepository sessionRepository;
    private final GameRoomRepository gameRoomRepository;

    public UpdateRoomNameUseCase(SessionRepository sessionRepository, GameRoomRepository gameRoomRepository) {
        this.sessionRepository = sessionRepository;
        this.gameRoomRepository = gameRoomRepository;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        // 1. Resolve Session
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return CommandResponse.unauthorized("Invalid session");
        }

        // 2. Resolve Parameters
        String roomIdStr = request.getPayload().get("roomId");
        String newName = request.getPayload().get("newName");

        if (roomIdStr == null || newName == null) {
            return CommandResponse.error("Missing parameters: roomId, newName");
        }

        GameRoomId roomId = GameRoomId.from(roomIdStr);
        GameRoom room = gameRoomRepository.findById(roomId).orElse(null);

        if (room == null) {
            return CommandResponse.error("Room not found");
        }

        // 3. Security: Only the host (player1) can rename the room
        if (!room.player1().playerId().equals(session.playerId())) {
            return CommandResponse.unauthorized("Only the host can rename the room");
        }

        // 4. Update Name
        room.updateName(newName);
        gameRoomRepository.save(room);

        // 5. Response
        Map<String, String> payload = new HashMap<>();
        payload.put("roomId", room.id().toString());
        payload.put("newName", room.name());
        
        return CommandResponse.ok(payload);
    }
}
