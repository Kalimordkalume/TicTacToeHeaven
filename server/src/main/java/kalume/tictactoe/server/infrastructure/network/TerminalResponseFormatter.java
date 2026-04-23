package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.StatusCode;
import kalume.tictactoe.shared.protocol.GameEvent;

import java.util.Map;

/**
 * Formats CommandResponse objects into human-readable strings for the terminal.
 */
public class TerminalResponseFormatter {
    public static final TerminalResponseFormatter INSTANCE = new TerminalResponseFormatter();

    public String format(CommandResponse response) {
        StringBuilder sb = new StringBuilder();

        if (response.getMessageId() != null) {
            sb.append(response.getMessageId()).append(" ");
        }

        if (response.getStatus() == StatusCode.OK) {
            sb.append("OK ");
        } else if (response.getStatus() == StatusCode.UNAUTHORIZED) {
            sb.append("UNAUTHORIZED ");
        } else {
            sb.append("ERROR ");
        }

        Map<String, String> payload = response.getPayload();
        
        // Custom formatting logic based on payload content
        if (payload.containsKey("error")) {
            sb.append(payload.get("error"));
        } else if (payload.containsKey("rooms")) {
            sb.append(payload.get("count")).append(" rooms available:\n");
            sb.append(payload.get("rooms"));
        } else if (payload.containsKey("sessionId")) {
            sb.append(" | sessionId:").append(payload.get("sessionId"))
              .append(" | playerId:").append(payload.get("playerId"));
        } else if (payload.containsKey("roomId")) {
            sb.append(" | roomId:").append(payload.get("roomId"))
              .append(" | status:").append(payload.getOrDefault("status", "N/A"));
        } else if (payload.isEmpty()) {
            sb.append("Success");
        } else {
            // General kv formatting
            payload.forEach((k, v) -> sb.append(" | ").append(k).append(":").append(v));
        }

        return sb.toString().trim();
    }

    public String formatEvent(GameEvent event) {
        StringBuilder sb = new StringBuilder("EVENT | type:");
        sb.append(event.type());
        event.payload().forEach((k, v) -> sb.append(" | ").append(k).append(":").append(v));
        return sb.toString().trim();
    }
}
