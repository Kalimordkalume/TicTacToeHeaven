package kalume.tictactoe.shared.domain;

import java.time.Instant;
import java.util.List;

/**
 * Shared DTO capturing the final outcome of a match.
 * Used for communication between the Game Server and the Persistence API.
 */
public record MatchRecord(
    String roomId,
    String playerX,
    String playerO,
    String result,
    List<Move> history,
    Instant timestamp
) {}
