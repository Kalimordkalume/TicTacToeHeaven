package kalume.tictactoe.server.domain.events;

import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.server.domain.player.Player;

public class GameStartedEvent implements DomainEvent {
    private final GameRoomId roomId;
    private final Player host;
    private final Player guest;

    public GameStartedEvent(GameRoomId roomId, Player host, Player guest) {
        this.roomId = roomId;
        this.host = host;
        this.guest = guest;
    }

    public GameRoomId getRoomId() {
        return roomId;
    }

    public Player getHost() {
        return host;
    }

    public Player getGuest() {
        return guest;
    }
}
