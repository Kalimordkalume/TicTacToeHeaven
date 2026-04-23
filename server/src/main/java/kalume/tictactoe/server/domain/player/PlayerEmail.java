package kalume.tictactoe.server.domain.player;

import java.util.Objects;

/**
 * Value Object representing a player's email with validation.
 */
public final class PlayerEmail {

    private final String value;

    private static final String REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
    private static final int MAX_LENGTH = 255;
    private static final int MIN_LENGTH = 3;

    private PlayerEmail(String value) {
        this.value = value;
    }

    public static PlayerEmail of(String rawEmail) {
        if (rawEmail == null) {
            throw PlayerException.nullPlayerEmail();
        }
        String normalized = normalize(rawEmail);
        validate(normalized);
        return new PlayerEmail(normalized);
    }

    public String value() {
        return value;
    }

    public String provider() {
        return value.substring(value.indexOf("@") + 1);
    }

    private static void validate(String email) {
        if (email == null || email.isBlank()) {
            throw PlayerException.nullPlayerEmail();
        }

        if (email.length() > MAX_LENGTH) {
            throw PlayerException.invalidEmailLength(email, MIN_LENGTH, MAX_LENGTH);
        }

        if (!email.matches(REGEX)) {
            throw PlayerException.invalidEmailFormat(email);
        }
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerEmail that)) return false;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
