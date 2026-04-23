package kalume.tictactoe.shared.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing the unique identity of a GameRoom.
 */
public final class GameRoomId {
    private final UUID value;

    private GameRoomId(UUID value) {
        if (value == null) {
            throw new IllegalArgumentException("GameRoomId value cannot be null");
        }
        this.value = value;
    }

    public static GameRoomId random() {
        return new GameRoomId(UUID.randomUUID());
    }

    public static GameRoomId from(UUID value) {
        return new GameRoomId(value);
    }

    public static GameRoomId from(String value) {
        try {
            return new GameRoomId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid GameRoomId format: " + value, e);
        }
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GameRoomId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
