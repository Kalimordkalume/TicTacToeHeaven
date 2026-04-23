package kalume.tictactoe.client.infrastructure.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Persists and loads the client session (sessionId + playerName) to a local file,
 * allowing the client to rehydrate its session across application restarts.
 */
public class SessionStore {
    private static final Logger logger = LoggerFactory.getLogger(SessionStore.class);
    
    private static Path storePath = Paths.get(
        System.getProperty("user.home"), ".tictactoe", "session.properties"
    );
    private static boolean anonymousMode = false;

    private static final String KEY_SESSION_ID = "sessionId";
    private static final String KEY_PLAYER_NAME = "playerName";
    private static final String KEY_PLAYER_AGE = "playerAge";
    private static final String KEY_PLAYER_EMAIL = "playerEmail";

    /**
     * Configures the session store behavior.
     * @param profileId Optional profile ID to differentiate session files.
     * @param anonymous If true, persistence is disabled.
     */
    public static void configure(String profileId, boolean anonymous) {
        anonymousMode = anonymous;
        if (profileId != null && !profileId.isBlank()) {
            storePath = Paths.get(
                System.getProperty("user.home"), ".tictactoe", "session_" + profileId + ".properties"
            );
            logger.info("SessionStore configured with profile '{}': {}", profileId, storePath);
        } else if (anonymous) {
            logger.info("SessionStore configured in ANONYMOUS mode (volatile session)");
        }
    }

    /**
     * Saves the session to disk.
     */
    public static void save(String sessionId, String playerName, Integer age, String email) {
        if (anonymousMode) return;
        try {
            Files.createDirectories(storePath.getParent());
            Properties props = new Properties();
            props.setProperty(KEY_SESSION_ID, sessionId != null ? sessionId : "");
            props.setProperty(KEY_PLAYER_NAME, playerName != null ? playerName : "");
            props.setProperty(KEY_PLAYER_AGE, age != null ? age.toString() : "");
            props.setProperty(KEY_PLAYER_EMAIL, email != null ? email : "");
            try (Writer writer = Files.newBufferedWriter(storePath)) {
                props.store(writer, "TicTacToe Heaven - Client Session");
            }
            logger.info("Session and profile saved for player '{}'", playerName);
        } catch (IOException e) {
            logger.warn("Could not save session to disk: {}", e.getMessage());
        }
    }

    /**
     * Loads the persisted session from disk, or returns null if none exists.
     */
    public static SavedSession load() {
        if (anonymousMode || !Files.exists(storePath)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(storePath)) {
            Properties props = new Properties();
            props.load(reader);
            String sessionId = props.getProperty(KEY_SESSION_ID, "");
            String playerName = props.getProperty(KEY_PLAYER_NAME, "");
            String ageStr = props.getProperty(KEY_PLAYER_AGE, "");
            String email = props.getProperty(KEY_PLAYER_EMAIL, "");
            
            Integer age = null;
            if (!ageStr.isEmpty()) {
                try { age = Integer.parseInt(ageStr); }
                catch (NumberFormatException e) { /* ignore */ }
            }

            if (!sessionId.isEmpty()) {
                logger.info("Found persisted session for player '{}'", playerName);
                return new SavedSession(sessionId, playerName, age, email);
            }
        } catch (IOException e) {
            logger.warn("Could not load session from disk: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Clears the persisted session from disk (e.g., on explicit disconnect).
     */
    public static void clear() {
        if (anonymousMode) return;
        try {
            Files.deleteIfExists(storePath);
            logger.info("Session cleared from disk.");
        } catch (IOException e) {
            logger.warn("Could not clear session from disk: {}", e.getMessage());
        }
    }

    /**
     * Simple value object holding the persisted session data.
     */
    public record SavedSession(String sessionId, String playerName, Integer playerAge, String playerEmail) {}
}
