package kalume.tictactoe.shared.protocol;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Standard response for a command request.
 */
public final class CommandResponse {
    private final StatusCode status;
    private final Map<String, String> payload;
    private String messageId;

    private CommandResponse(StatusCode status, Map<String, String> payload) {
        this.status = status;
        this.payload = payload != null ? payload : Collections.emptyMap();
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public static CommandResponse ok(Map<String, String> payload) {
        return new CommandResponse(StatusCode.OK, payload);
    }

    public static CommandResponse ok() {
        return new CommandResponse(StatusCode.OK, Collections.emptyMap());
    }

    public static CommandResponse error(String message) {
        Map<String, String> errorPayload = new HashMap<>();
        errorPayload.put("error", message);
        return new CommandResponse(StatusCode.ERROR, errorPayload);
    }

    public static CommandResponse unauthorized(String message) {
        Map<String, String> errorPayload = new HashMap<>();
        errorPayload.put("error", message);
        return new CommandResponse(StatusCode.UNAUTHORIZED, errorPayload);
    }

    public StatusCode getStatus() {
        return status;
    }

    public Map<String, String> getPayload() {
        return Collections.unmodifiableMap(payload);
    }
}
