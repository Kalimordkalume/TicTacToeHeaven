package kalume.tictactoe.server.domain;

import kalume.tictactoe.shared.domain.GameBoard;
import kalume.tictactoe.shared.domain.GameStatus;
import kalume.tictactoe.shared.domain.Move;
import kalume.tictactoe.shared.domain.Symbol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Domain Entity representing a single match instance.
 * It encapsulates the board, the turn logic and the game rules.
 */
public class Game {
    private final GameBoard board;
    private Symbol currentTurn;
    private GameStatus status;
    private final List<Move> history;

    private Game(GameBoard board, Symbol startingTurn) {
        this.board = board;
        this.currentTurn = startingTurn;
        this.status = GameStatus.IN_PROGRESS;
        this.history = new ArrayList<>();
    }

    /**
     * Starts a new game with X as the starting player.
     */
    public static Game startNew() {
        return new Game(GameBoard.emptyBoard(), Symbol.X);
    }

    /**
     * Reconstructs a game state (e.g., from a repository).
     */
    public static Game reconstitute(GameBoard board, Symbol currentTurn, GameStatus status, List<Move> history) {
        Game game = new Game(board, currentTurn);
        game.status = status;
        game.history.addAll(history);
        return game;
    }

    public synchronized void makeMove(Move move) {
        ensureInProgress();
        ensureIsPlayerTurn(move.symbol());

        board.placeSymbol(move.row(), move.col(), move.symbol());
        history.add(move);

        updateGameStatus(move.symbol());
        
        if (status == GameStatus.IN_PROGRESS) {
            switchTurn();
        }
    }

    private void updateGameStatus(Symbol lastPlayer) {
        if (board.hasWinner(lastPlayer)) {
            status = (lastPlayer == Symbol.X) ? GameStatus.X_WON : GameStatus.O_WON;
        } else if (board.isFull()) {
            status = GameStatus.DRAW;
        }
    }

    private void switchTurn() {
        currentTurn = (currentTurn == Symbol.X) ? Symbol.O : Symbol.X;
    }

    private void ensureInProgress() {
        if (status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Game is already finished");
        }
    }

    private void ensureIsPlayerTurn(Symbol symbol) {
        if (currentTurn != symbol) {
            throw new IllegalStateException("It is not " + symbol + "'s turn");
        }
    }

    // --- Getters ---

    public GameBoard board() {
        return board;
    }

    public Symbol currentTurn() {
        return currentTurn;
    }

    public GameStatus status() {
        return status;
    }

    public List<Move> history() {
        return Collections.unmodifiableList(history);
    }

    public boolean isFinished() {
        return status != GameStatus.IN_PROGRESS;
    }
}
