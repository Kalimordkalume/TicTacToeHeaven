package kalume.tictactoe.client.domain;

import kalume.tictactoe.shared.domain.Symbol;

public class Board {
    private final Symbol[][] grid;

    public Board() {
        this.grid = new Symbol[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                grid[i][j] = Symbol.NONE;
            }
        }
    }

    public void setCell(int row, int col, Symbol symbol) {
        if (row >= 0 && row < 3 && col >= 0 && col < 3) {
            grid[row][col] = symbol;
        }
    }

    public Symbol getCell(int row, int col) {
        if (row >= 0 && row < 3 && col >= 0 && col < 3) {
            return grid[row][col];
        }
        return Symbol.NONE;
    }

    public void clear() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                grid[i][j] = Symbol.NONE;
            }
        }
    }
}
