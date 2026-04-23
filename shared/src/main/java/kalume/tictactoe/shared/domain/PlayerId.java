package kalume.tictactoe.shared.domain;

import kalume.tictactoe.shared.domain.exceptions.DomainException;

import java.text.MessageFormat;
import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a unique Identifier for a Player.
 */
public final class PlayerId {
    private final UUID value;

    private PlayerId(UUID value) {
        if (value == null) {
            throw new DomainException("Player ID cannot be null");
        }
        this.value = value;
    }

    public UUID value() {
        return value;
    }

    public static PlayerId newId() {
        return new PlayerId(UUID.randomUUID());
    }

    public static PlayerId from(UUID value) {
        return new PlayerId(value);
    }

    public static PlayerId from(String value) {
        try {
            return new PlayerId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new DomainException(MessageFormat.format("''{0}'' is not a valid player ID format", value));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerId playerId)) return false;
        return Objects.equals(value, playerId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
