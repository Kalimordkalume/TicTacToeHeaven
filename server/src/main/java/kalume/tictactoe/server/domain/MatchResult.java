package kalume.tictactoe.server.domain;

import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.shared.domain.GameRoomId;
import kalume.tictactoe.shared.domain.GameStatus;
import kalume.tictactoe.shared.domain.Move;

import java.time.Instant;
import java.util.List;

/**
 * Domain Record capturing the final outcome of a match.
 */
public record MatchResult(
    GameRoomId roomId,
    Player playerX,
    Player playerO,
    GameStatus result,
    List<Move> history,
    Instant timestamp
) {}
