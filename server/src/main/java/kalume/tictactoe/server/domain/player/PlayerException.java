package kalume.tictactoe.server.domain.player;

import kalume.tictactoe.shared.domain.exceptions.DomainException;

import java.text.MessageFormat;

/**
 * Custom exceptions for the Player domain.
 */
public class PlayerException extends DomainException {

    public PlayerException(String message) {
        super(message);
    }

    public PlayerException(String message, Throwable cause) {
        super(message, cause);
    }

    // --- PlayerId ---

    public static PlayerException invalidPlayerId(String attemptedValue) {
        String pattern = "''{0}'' is not a valid player ID. Ensure it follows UUID format.";
        return new PlayerException(MessageFormat.format(pattern, attemptedValue));
    }

    public static PlayerException invalidPlayerId(String attemptedValue, Throwable cause) {
        String pattern = "''{0}'' is not a valid player ID. Ensure it follows UUID format.";
        return new PlayerException(MessageFormat.format(pattern, attemptedValue), cause);
    }

    // --- PlayerName ---

    public static PlayerException nullPlayerName() {
        return new PlayerException("Player name cannot be null.");
    }

    public static PlayerException blankPlayerName() {
        return new PlayerException("Player name cannot be blank.");
    }

    public static PlayerException invalidPlayerNameLength(String attemptedValue, int min, int max) {
        if (attemptedValue.length() < min) {
            String pattern = "Invalid PlayerName ''{0}''. Length {1} is below minimum of {2}.";
            return new PlayerException(MessageFormat.format(pattern, attemptedValue, attemptedValue.length(), min));
        }
        String pattern = "Invalid PlayerName ''{0}''. Length {1} exceeds maximum of {2}.";
        return new PlayerException(MessageFormat.format(pattern, attemptedValue, attemptedValue.length(), max));
    }

    // --- PlayerEmail ---

    public static PlayerException nullPlayerEmail() {
        return new PlayerException("PlayerEmail cannot be null.");
    }

    public static PlayerException invalidEmailLength(String value, int min, int max) {
        if (value.length() < min) {
            String pattern = "Invalid PlayerEmail ''{0}''. Length {1} is below minimum of {2}.";
            return new PlayerException(MessageFormat.format(pattern, value, value.length(), min));
        }
        String pattern = "Invalid PlayerEmail ''{0}''. Length {1} exceeds maximum of {2}.";
        return new PlayerException(MessageFormat.format(pattern, value, value.length(), max));
    }

    public static PlayerException invalidEmailFormat(String value) {
        String pattern = "Invalid PlayerEmail ''{0}''. Must contain ''@'' and a domain (e.g. user@example.com).";
        return new PlayerException(MessageFormat.format(pattern, value));
    }

    // --- PlayerAge ---

    public static PlayerException invalidPlayerAge(int attemptedValue, int min, int max) {
        String pattern = "Invalid PlayerAge {0}. Age must be between {1} and {2}.";
        return new PlayerException(MessageFormat.format(pattern, attemptedValue, min, max));
    }

    // --- Player (null guards) ---

    public static PlayerException nullPlayerField(String fieldName) {
        String pattern = "Player field ''{0}'' cannot be null.";
        return new PlayerException(MessageFormat.format(pattern, fieldName));
    }
}
