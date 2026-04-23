package kalume.tictactoe.server.domain.events;

import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.PlayerId;

public class MovePlayedEvent implements DomainEvent {
    private final GameRoomId roomId;
    private final PlayerId playerId;
    private final int row;
    private final int col;

    public MovePlayedEvent(GameRoomId roomId, PlayerId playerId, int row, int col) {
        this.roomId = roomId;
        this.playerId = playerId;
        this.row = row;
        this.col = col;
    }

    public GameRoomId getRoomId() {
        return roomId;
    }

    public PlayerId getPlayerId() {
        return playerId;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}
