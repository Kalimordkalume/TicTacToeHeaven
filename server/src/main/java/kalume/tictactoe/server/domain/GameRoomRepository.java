package kalume.tictactoe.server.domain;

import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.PlayerId;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for GameRoom persistence.
 */
public interface GameRoomRepository {
    /**
     * Finds a GameRoom by its unique ID.
     */
    Optional<GameRoom> findById(GameRoomId id);

    /**
     * Finds rooms that are waiting for a second player.
     */
    List<GameRoom> findAvailableRooms();

    /**
     * Saves or updates a GameRoom.
     */
    void save(GameRoom room);

    /**
     * Deletes a GameRoom.
     */
    void delete(GameRoomId id);

    /**
     * Finds the room where the specified player is participating.
     */
    Optional<GameRoom> findByPlayerId(PlayerId playerId);
}
