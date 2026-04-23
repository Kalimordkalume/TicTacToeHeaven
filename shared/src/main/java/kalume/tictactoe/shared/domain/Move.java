package kalume.tictactoe.shared.domain;

/**
 * Value Object representing a single move on the Tic-Tac-Toe board.
 * Now using a record for automatic JSON serialization support.
 */
public record Move(int row, int col, Symbol symbol) {
    
    public Move {
        if (symbol == null || symbol == Symbol.NONE) {
            throw new IllegalArgumentException("Move must have a valid symbol (X or O)");
        }
    }

    /**
     * Legacy factory method for transition. 
     * @deprecated Use the constructor directly or new Move(...)
     */
    @Deprecated
    public static Move of(int row, int col, Symbol symbol) {
        return new Move(row, col, symbol);
    }
}
