package kalume.tictactoe.shared.protocol;

import java.util.Collections;
import java.util.Map;

/**
 * Represents a request sent between client and server.
 */
public final class CommandRequest {
    private final CommandType type;
    private final Map<String, String> payload;
    private final String messageId;

    public CommandRequest(CommandType type, Map<String, String> payload) {
        this(type, payload, null);
    }

    public CommandRequest(CommandType type, Map<String, String> payload, String messageId) {
        this.type = type;
        this.payload = payload != null ? payload : Collections.emptyMap();
        this.messageId = messageId;
    }

    public String getMessageId() {
        return messageId;
    }

    public CommandType getType() {
        return type;
    }

    public Map<String, String> getPayload() {
        return Collections.unmodifiableMap(payload);
    }

    public String getParam(String key) {
        return payload.get(key);
    }
}
