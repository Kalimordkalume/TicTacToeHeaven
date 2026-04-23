package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Use Case responsible for listing available game rooms.
 */
public class ListGamesUseCase implements UseCase {
    private final GameRoomRepository gameRoomRepository;

    public ListGamesUseCase(GameRoomRepository gameRoomRepository) {
        this.gameRoomRepository = gameRoomRepository;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        List<GameRoom> availableRooms = gameRoomRepository.findAvailableRooms();

        Map<String, String> payload = new HashMap<>();
        
        StringBuilder sb = new StringBuilder();
        for (GameRoom room : availableRooms) {
            sb.append("RoomID:").append(room.id())
              .append(" | Name:").append(room.name())
              .append(" | Status:").append(room.status())
              .append("\n");
        }
        String roomsStr = sb.toString();
        
        payload.put("rooms", roomsStr);
        payload.put("count", String.valueOf(availableRooms.size()));

        return CommandResponse.ok(payload);
    }
}
