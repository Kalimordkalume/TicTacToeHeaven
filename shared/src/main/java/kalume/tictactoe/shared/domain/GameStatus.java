package kalume.tictactoe.shared.domain;

/**
 * Lifecycle states of a Tic-Tac-Toe game match.
 */
public enum GameStatus {
    WAITING_FOR_PLAYERS,
    IN_PROGRESS,
    X_WON,
    O_WON,
    DRAW
}
