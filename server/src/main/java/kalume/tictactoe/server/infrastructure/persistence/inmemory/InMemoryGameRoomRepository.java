package kalume.tictactoe.server.infrastructure.persistence.inmemory;

import kalume.tictactoe.server.domain.GameRoom;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.RoomStatus;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe In-Memory implementation of the GameRoom Repository.
 */
public class InMemoryGameRoomRepository implements GameRoomRepository {
    private final Map<GameRoomId, GameRoom> rooms = new ConcurrentHashMap<>();

    @Override
    public Optional<GameRoom> findById(GameRoomId id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public List<GameRoom> findAvailableRooms() {
        return rooms.values().stream()
                .filter(room -> room.status() == RoomStatus.WAITING_FOR_PLAYER)
                .collect(Collectors.toList());
    }

    @Override
    public void save(GameRoom room) {
        rooms.put(room.id(), room);
    }

    @Override
    public void delete(GameRoomId id) {
        rooms.remove(id);
    }

    @Override
    public Optional<GameRoom> findByPlayerId(PlayerId playerId) {
        return rooms.values().stream()
                .filter(room -> room.player1().playerId().equals(playerId) || 
                       (room.player2().isPresent() && room.player2().get().playerId().equals(playerId)))
                .findFirst();
    }
}
