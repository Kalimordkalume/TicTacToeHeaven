package kalume.tictactoe.shared.domain;

import kalume.tictactoe.shared.domain.exceptions.InvalidPositionException;
import kalume.tictactoe.shared.domain.exceptions.PositionOccupiedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GameBoard — Domain Logic")
class GameBoardTest {

    private GameBoard board;

    @BeforeEach
    void setUp() {
        board = GameBoard.emptyBoard();
    }

    @Nested
    @DisplayName("Empty Board Construction")
    class EmptyBoard {

        @Test
        @DisplayName("An empty board is a 3×3 grid filled with NONE")
        void emptyBoardShouldHaveAllNone() {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    assertThat(board.getSymbol(r, c)).isEqualTo(Symbol.NONE);
                }
            }
        }

        @Test
        @DisplayName("An empty board is not full")
        void emptyBoardShouldNotBeFull() {
            assertThat(board.isFull()).isFalse();
        }

        @Test
        @DisplayName("An empty board has no winner")
        void emptyBoardShouldHaveNoWinner() {
            assertThat(board.hasWinner(Symbol.X)).isFalse();
            assertThat(board.hasWinner(Symbol.O)).isFalse();
        }
    }

    @Nested
    @DisplayName("Symbol Placement")
    class Placement {

        @Test
        @DisplayName("Placing X on an empty cell should succeed")
        void placeXOnEmptyCell() {
            board.placeSymbol(0, 0, Symbol.X);
            assertThat(board.getSymbol(0, 0)).isEqualTo(Symbol.X);
        }

        @Test
        @DisplayName("Placing NONE should throw IllegalArgumentException")
        void placeNoneShouldThrow() {
            assertThatThrownBy(() -> board.placeSymbol(0, 0, Symbol.NONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("NONE");
        }

        @Test
        @DisplayName("Placing null symbol should throw IllegalArgumentException")
        void placeNullShouldThrow() {
            assertThatThrownBy(() -> board.placeSymbol(0, 0, null))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Placing on an occupied cell throws PositionOccupiedException")
        void placeOnOccupiedShouldThrow() {
            board.placeSymbol(1, 1, Symbol.X);
            assertThatThrownBy(() -> board.placeSymbol(1, 1, Symbol.O))
                .isInstanceOf(PositionOccupiedException.class)
                .hasMessageContaining("[1, 1]");
        }
    }

    @Nested
    @DisplayName("Out-of-Bounds Rejection")
    class OutOfBounds {

        @ParameterizedTest(name = "Position [{0}, {1}] is out of bounds")
        @CsvSource({
            "-1,  0",
            " 0, -1",
            " 3,  0",
            " 0,  3",
            " 5,  5",
            "-1, -1"
        })
        @DisplayName("Placing outside 0-2 range throws InvalidPositionException")
        void outOfBoundsShouldThrow(int row, int col) {
            assertThatThrownBy(() -> board.placeSymbol(row, col, Symbol.X))
                .isInstanceOf(InvalidPositionException.class)
                .hasMessageContaining("out of bounds");
        }

        @ParameterizedTest(name = "Reading position [{0}, {1}] throws InvalidPositionException")
        @CsvSource({"-1, 0", "0, 3"})
        @DisplayName("getSymbol outside range throws InvalidPositionException")
        void getSymbolOutOfBoundsShouldThrow(int row, int col) {
            assertThatThrownBy(() -> board.getSymbol(row, col))
                .isInstanceOf(InvalidPositionException.class);
        }
    }

    @Nested
    @DisplayName("isFull()")
    class FullBoard {

        @Test
        @DisplayName("A board with all 9 cells occupied is full")
        void fullBoardShouldReturnTrue() {
            // X O X
            // X X O
            // O X O
            Symbol[][] grid = {
                {Symbol.X, Symbol.O, Symbol.X},
                {Symbol.X, Symbol.X, Symbol.O},
                {Symbol.O, Symbol.X, Symbol.O}
            };
            fillBoard(grid);
            assertThat(board.isFull()).isTrue();
        }

        @Test
        @DisplayName("A board with 8 cells occupied is not full")
        void almostFullBoardShouldReturnFalse() {
            Symbol[][] grid = {
                {Symbol.X, Symbol.O, Symbol.X},
                {Symbol.X, Symbol.X, Symbol.O},
                {Symbol.O, Symbol.X, Symbol.NONE}
            };
            fillBoard(grid);
            assertThat(board.isFull()).isFalse();
        }
    }

    @Nested
    @DisplayName("Win Detection")
    class WinDetection {

        @Test
        @DisplayName("X wins on row 0")
        void xWinsRow0() {
            board.placeSymbol(0, 0, Symbol.X);
            board.placeSymbol(0, 1, Symbol.X);
            board.placeSymbol(0, 2, Symbol.X);
            assertThat(board.hasWinner(Symbol.X)).isTrue();
            assertThat(board.hasWinner(Symbol.O)).isFalse();
        }

        @Test
        @DisplayName("O wins on column 2")
        void oWinsColumn2() {
            board.placeSymbol(0, 2, Symbol.O);
            board.placeSymbol(1, 2, Symbol.O);
            board.placeSymbol(2, 2, Symbol.O);
            assertThat(board.hasWinner(Symbol.O)).isTrue();
        }

        @Test
        @DisplayName("X wins on leading diagonal")
        void xWinsLeadDiagonal() {
            board.placeSymbol(0, 0, Symbol.X);
            board.placeSymbol(1, 1, Symbol.X);
            board.placeSymbol(2, 2, Symbol.X);
            assertThat(board.hasWinner(Symbol.X)).isTrue();
        }

        @Test
        @DisplayName("O wins on anti-diagonal")
        void oWinsAntiDiagonal() {
            board.placeSymbol(0, 2, Symbol.O);
            board.placeSymbol(1, 1, Symbol.O);
            board.placeSymbol(2, 0, Symbol.O);
            assertThat(board.hasWinner(Symbol.O)).isTrue();
        }

        @Test
        @DisplayName("Draw board (full, no winner)")
        void drawBoardHasNoWinner() {
            // X O X
            // X O O
            // O X X
            Symbol[][] grid = {
                {Symbol.X, Symbol.O, Symbol.X},
                {Symbol.X, Symbol.O, Symbol.O},
                {Symbol.O, Symbol.X, Symbol.X}
            };
            fillBoard(grid);
            assertThat(board.isFull()).isTrue();
            assertThat(board.hasWinner(Symbol.X)).isFalse();
            assertThat(board.hasWinner(Symbol.O)).isFalse();
        }

        @Test
        @DisplayName("hasWinner with NONE always returns false")
        void hasWinnerWithNoneShouldBeFalse() {
            assertThat(board.hasWinner(Symbol.NONE)).isFalse();
        }

        @Test
        @DisplayName("hasWinner with null always returns false")
        void hasWinnerWithNullShouldBeFalse() {
            assertThat(board.hasWinner(null)).isFalse();
        }

        @Test
        @DisplayName("X wins on every row")
        void xWinsAllRows() {
            for (int row = 0; row < 3; row++) {
                GameBoard b = GameBoard.emptyBoard();
                b.placeSymbol(row, 0, Symbol.X);
                b.placeSymbol(row, 1, Symbol.X);
                b.placeSymbol(row, 2, Symbol.X);
                assertThat(b.hasWinner(Symbol.X))
                    .as("X should win on row %d", row)
                    .isTrue();
            }
        }

        @Test
        @DisplayName("O wins on every column")
        void oWinsAllColumns() {
            for (int col = 0; col < 3; col++) {
                GameBoard b = GameBoard.emptyBoard();
                b.placeSymbol(0, col, Symbol.O);
                b.placeSymbol(1, col, Symbol.O);
                b.placeSymbol(2, col, Symbol.O);
                assertThat(b.hasWinner(Symbol.O))
                    .as("O should win on column %d", col)
                    .isTrue();
            }
        }
    }

    // --- Helper ---

    private void fillBoard(Symbol[][] grid) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (grid[r][c] != Symbol.NONE) {
                    board.placeSymbol(r, c, grid[r][c]);
                }
            }
        }
    }
}
