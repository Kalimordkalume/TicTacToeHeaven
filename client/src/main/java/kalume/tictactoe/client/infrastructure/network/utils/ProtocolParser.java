package kalume.tictactoe.client.infrastructure.network.utils;

/**
 * Utility class to centralize protocol string formatting and parsing.
 * Shared by Infrastructure and Application layers if needed.
 */
public class ProtocolParser {

    public static String formatCommand(String id, String command, String... args) {
        StringBuilder sb = new StringBuilder();
        if (id != null && !id.isEmpty()) {
            sb.append(id).append(" ");
        }
        sb.append(command);
        for (String arg : args) {
            sb.append(" ").append(arg);
        }
        return sb.toString();
    }

    public static String extractValue(String line, String key) {
        String lowerLine = line.toLowerCase();
        String lowerKey = key.toLowerCase() + ":";
        int index = lowerLine.indexOf(lowerKey);
        if (index == -1) return "";
        
        int start = index + lowerKey.length();
        // Skip whitespace after colon
        while (start < line.length() && Character.isWhitespace(line.charAt(start))) {
            start++;
        }
        
        // We standardized the protocol to use " | " as the mandatory field separator.
        // This allows each value to safely contain spaces (e.g. room names or player names).
        int end = line.indexOf(" | ", start);
        if (end == -1) {
            end = line.length();
        }
        
        return line.substring(start, end).trim();
    }

    public static String extractMessageId(String line) {
        if (line != null && line.startsWith("MSG_")) {
            int spaceIndex = line.indexOf(" ");
            if (spaceIndex != -1) {
                return line.substring(0, spaceIndex);
            }
        }
        return null;
    }

    public static String removeMessageId(String line) {
        String id = extractMessageId(line);
        if (id != null) {
            return line.substring(id.length()).trim();
        }
        return line;
    }
}
