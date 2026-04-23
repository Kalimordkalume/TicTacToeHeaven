package kalume.tictactoe.shared.domain;

import kalume.tictactoe.shared.domain.exceptions.InvalidPositionException;
import kalume.tictactoe.shared.domain.exceptions.PositionOccupiedException;

import java.util.Arrays;

/**
 * Representation of the 3x3 game grid and its logic.
 */
public class GameBoard {
    private final Symbol[][] grid;
    private static final int SIZE = 3;

    private GameBoard() {
        this.grid = new Symbol[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            Arrays.fill(grid[i], Symbol.NONE);
        }
    }

    /**
     * Factory method creating a 3x3 board filled with NONE symbols.
     */
    public static GameBoard emptyBoard() {
        return new GameBoard();
    }

    public void placeSymbol(int row, int col, Symbol symbol) {
        validatePosition(row, col);
        
        if (symbol == null || symbol == Symbol.NONE) {
            throw new IllegalArgumentException("Cannot place a null or NONE symbol");
        }
        
        if (grid[row][col] != Symbol.NONE) {
            throw new PositionOccupiedException(
                String.format("Position [%d, %d] is already occupied by %s", row, col, grid[row][col])
            );
        }

        grid[row][col] = symbol;
    }

    public Symbol getSymbol(int row, int col) {
        validatePosition(row, col);
        return grid[row][col];
    }

    /**
     * Checks if the board is completely filled (no NONE symbols).
     */
    public boolean isFull() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == Symbol.NONE) return false;
            }
        }
        return true;
    }

    /**
     * Determines if the specified symbol has achieved 3 in a row, column or diagonal.
     */
    public boolean hasWinner(Symbol symbol) {
        if (symbol == null || symbol == Symbol.NONE) return false;

        // Check Rows and Columns
        for (int i = 0; i < SIZE; i++) {
            if (checkRow(i, symbol) || checkColumn(i, symbol)) {
                return true;
            }
        }

        // Check Diagonals
        return checkLeadDiagonal(symbol) || checkAntiDiagonal(symbol);
    }

    private boolean checkRow(int row, Symbol symbol) {
        return grid[row][0] == symbol && grid[row][1] == symbol && grid[row][2] == symbol;
    }

    private boolean checkColumn(int col, Symbol symbol) {
        return grid[0][col] == symbol && grid[1][col] == symbol && grid[2][col] == symbol;
    }

    private boolean checkLeadDiagonal(Symbol symbol) {
        return grid[0][0] == symbol && grid[1][1] == symbol && grid[2][2] == symbol;
    }

    private boolean checkAntiDiagonal(Symbol symbol) {
        return grid[0][2] == symbol && grid[1][1] == symbol && grid[2][0] == symbol;
    }

    private void validatePosition(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new InvalidPositionException(
                String.format("Position [%d, %d] is out of bounds (0-2)", row, col)
            );
        }
    }
}
