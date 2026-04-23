package kalume.tictactoe.server.domain.player;

import java.util.Objects;

/**
 * Value Object representing a player's age with validation.
 */
public class PlayerAge {
    private final int value;
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 150;

    private PlayerAge(int value) {
        validateInput(value);
        this.value = value;
    }

    public static PlayerAge of(int value) {
        return new PlayerAge(value);
    }

    public int value() {
        return value;
    }

    private void validateInput(int value) {
        ensureMinAge(value);
        ensureMaxAge(value);
    }

    private void ensureMaxAge(int value) {
        if (value > MAX_AGE) {
            throw PlayerException.invalidPlayerAge(value, MIN_AGE, MAX_AGE);
        }
    }

    private void ensureMinAge(int value) {
        if (value < MIN_AGE) {
            throw PlayerException.invalidPlayerAge(value, MIN_AGE, MAX_AGE);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerAge playerAge)) return false;
        return value == playerAge.value;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
