package kalume.tictactoe.shared.protocol;

import java.time.Instant;
import java.util.Map;

/**
 * Common data structure for all Application-level events.
 */
public record GameEvent(
    String type,
    Instant timestamp,
    Map<String, Object> payload
) {}
