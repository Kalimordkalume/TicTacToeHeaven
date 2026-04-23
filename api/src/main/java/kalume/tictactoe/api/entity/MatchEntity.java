package kalume.tictactoe.api.entity;

import jakarta.persistence.*;
import kalume.tictactoe.shared.domain.Move;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matches")
public class MatchEntity {
    @Id
    private UUID id;

    @Column(name = "room_id", nullable = false)
    private String roomId;

    @Column(name = "player_x", nullable = false)
    private String playerX;

    @Column(name = "player_o", nullable = false)
    private String playerO;

    @Column(nullable = false)
    private String result;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<Move> history;

    @Column(nullable = false)
    private Instant timestamp;

    public MatchEntity() {}

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getPlayerX() { return playerX; }
    public void setPlayerX(String playerX) { this.playerX = playerX; }
    public String getPlayerO() { return playerO; }
    public void setPlayerO(String playerO) { this.playerO = playerO; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public List<Move> getHistory() { return history; }
    public void setHistory(List<Move> history) { this.history = history; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
