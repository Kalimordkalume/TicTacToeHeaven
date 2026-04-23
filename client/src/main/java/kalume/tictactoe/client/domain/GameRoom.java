package kalume.tictactoe.client.domain;

/**
 * Client-side representation of a GameRoom.
 */
public class GameRoom {
    private final String id;
    private String status;
    private String friendlyName;
    private Player playerX;
    private Player playerO;

    public GameRoom(String id, String status) {
        this(id, status, kalume.tictactoe.client.ui.utils.RoomNameGenerator.generate(id));
    }

    public GameRoom(String id, String status, String name) {
        this.id = id;
        this.status = status;
        this.friendlyName = name != null ? name : kalume.tictactoe.client.ui.utils.RoomNameGenerator.generate(id);
        this.playerX = Player.empty();
        this.playerO = Player.empty();
    }

    public String getId() { return id; }
    public String getFriendlyName() { return friendlyName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Player getPlayerX() { return playerX; }
    public void setPlayerX(Player playerX) { this.playerX = playerX; }

    public Player getPlayerO() { return playerO; }
    public void setPlayerO(Player playerO) { this.playerO = playerO; }
    
    public String getShortId() {
        return id.length() > 8 ? "#" + id.substring(0, 8) : "#" + id;
    }

    @Override
    public String toString() {
        return friendlyName + " (" + getShortId() + ")";
    }
}
