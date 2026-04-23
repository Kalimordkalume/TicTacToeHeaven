package kalume.tictactoe.server.domain.player;

import java.util.Objects;

/**
 * Value Object representing a player's name with validation.
 */
public class PlayerName {
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 100;

    private final String value;

    private PlayerName(String value) {
        ensureNotNull(value);
        ensureNotBlank(value);
        ensureMinLength(value);
        ensureMaxLength(value);
        this.value = value;
    }

    public static PlayerName createAnonymous() {
        return of("Anonymous");
    }

    public static PlayerName of(String value) {
        return new PlayerName(value);
    }

    private void ensureNotNull(String value) {
        if (value == null) {
            throw PlayerException.nullPlayerName();
        }
    }

    private void ensureNotBlank(String value) {
        if (value.isBlank()) {
            throw PlayerException.blankPlayerName();
        }
    }

    private void ensureMinLength(String value) {
        if (value.length() < MIN_LENGTH) {
            throw PlayerException.invalidPlayerNameLength(value, MIN_LENGTH, MAX_LENGTH);
        }
    }

    private void ensureMaxLength(String value) {
        if (value.length() > MAX_LENGTH) {
            throw PlayerException.invalidPlayerNameLength(value, MAX_LENGTH, MAX_LENGTH);
        }
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerName that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
