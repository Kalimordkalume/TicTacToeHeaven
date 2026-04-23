package kalume.tictactoe.server.domain.events;

import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.GameStatus;

public class GameFinishedEvent implements DomainEvent {
    private final GameRoomId roomId;
    private final GameStatus finalStatus;

    public GameFinishedEvent(GameRoomId roomId, GameStatus finalStatus) {
        this.roomId = roomId;
        this.finalStatus = finalStatus;
    }

    public GameRoomId getRoomId() {
        return roomId;
    }

    public GameStatus getFinalStatus() {
        return finalStatus;
    }
}
