package kalume.tictactoe.client.ui.utils;

import java.util.Random;

/**
 * Utility to generate friendly, deterministic names for game rooms based on their ID.
 */
public class RoomNameGenerator {
    private static final String[] ADJECTIVES = {
        "Golden", "Shadow", "Ancient", "Cyber", "Celestial", "Mystic", "Iron", "Vibrant",
        "Neon", "Silver", "Eternal", "Frozen", "Burning", "hidden", "Cosmic", "Grand"
    };

    private static final String[] NOUNS = {
        "Citadel", "Portal", "Galaxy", "Nexus", "Kingdom", "Glory", "Echo", "Vault",
        "Sanctum", "Arena", "Orbit", "Temple", "Station", "Bastion", "Summit", "Peak"
    };

    /**
     * Generates a friendly name from a given ID String.
     * The name is deterministic for the same ID.
     */
    public static String generate(String id) {
        if (id == null || id.isEmpty()) return "Unknown Room";
        
        // Use hash code as seed for reproducibility
        long seed = id.hashCode();
        Random random = new Random(seed);
        
        String adjective = ADJECTIVES[random.nextInt(ADJECTIVES.length)];
        String noun = NOUNS[random.nextInt(NOUNS.length)];
        
        return adjective + " " + noun;
    }
}
