package kalume.tictactoe.server.domain;

import kalume.tictactoe.shared.domain.GameStatus;
import kalume.tictactoe.shared.domain.Move;
import kalume.tictactoe.shared.domain.Symbol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Game — Domain Entity")
class GameTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = Game.startNew();
    }

    @Nested
    @DisplayName("Initial State")
    class InitialState {

        @Test
        @DisplayName("New game starts with X's turn")
        void shouldStartWithXTurn() {
            assertThat(game.currentTurn()).isEqualTo(Symbol.X);
        }

        @Test
        @DisplayName("New game is IN_PROGRESS")
        void shouldBeInProgress() {
            assertThat(game.status()).isEqualTo(GameStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("New game is not finished")
        void shouldNotBeFinished() {
            assertThat(game.isFinished()).isFalse();
        }

        @Test
        @DisplayName("New game has empty history")
        void shouldHaveEmptyHistory() {
            assertThat(game.history()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Turn Management")
    class TurnManagement {

        @Test
        @DisplayName("After X plays, turn switches to O")
        void turnShouldSwitchAfterMove() {
            game.makeMove(new Move(0, 0, Symbol.X));
            assertThat(game.currentTurn()).isEqualTo(Symbol.O);
        }

        @Test
        @DisplayName("After X and O play, turn is back to X")
        void turnShouldAlternate() {
            game.makeMove(new Move(0, 0, Symbol.X));
            game.makeMove(new Move(1, 1, Symbol.O));
            assertThat(game.currentTurn()).isEqualTo(Symbol.X);
        }

        @Test
        @DisplayName("Playing out of turn throws IllegalStateException")
        void outOfTurnShouldThrow() {
            assertThatThrownBy(() -> game.makeMove(new Move(0, 0, Symbol.O)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not");
        }
    }

    @Nested
    @DisplayName("Win Detection")
    class WinDetection {

        @Test
        @DisplayName("X wins with top row → status X_WON")
        void xWinsTopRow() {
            game.makeMove(new Move(0, 0, Symbol.X));
            game.makeMove(new Move(1, 0, Symbol.O));
            game.makeMove(new Move(0, 1, Symbol.X));
            game.makeMove(new Move(1, 1, Symbol.O));
            game.makeMove(new Move(0, 2, Symbol.X));

            assertThat(game.status()).isEqualTo(GameStatus.X_WON);
            assertThat(game.isFinished()).isTrue();
        }

        @Test
        @DisplayName("O wins with diagonal → status O_WON")
        void oWinsDiagonal() {
            // X at (0,0), O at (0,2)
            // X at (2,0), O at (1,1)
            // X at (2,2), O at (2,0)... wait, (2,0) is free? let me redo
            // Anti-diagonal: O at (0,2), (1,1), (2,0)
            game.makeMove(new Move(0, 0, Symbol.X));  // X
            game.makeMove(new Move(0, 2, Symbol.O));  // O
            game.makeMove(new Move(1, 0, Symbol.X));  // X
            game.makeMove(new Move(1, 1, Symbol.O));  // O
            game.makeMove(new Move(2, 2, Symbol.X));  // X
            game.makeMove(new Move(2, 0, Symbol.O));  // O wins anti-diagonal

            assertThat(game.status()).isEqualTo(GameStatus.O_WON);
            assertThat(game.isFinished()).isTrue();
        }
    }

    @Nested
    @DisplayName("Draw Detection")
    class DrawDetection {

        @Test
        @DisplayName("Full board with no winner → DRAW")
        void fullBoardNoWinnerShouldBeDraw() {
            // X O X
            // X X O
            // O X O
            game.makeMove(new Move(0, 0, Symbol.X));
            game.makeMove(new Move(0, 1, Symbol.O));
            game.makeMove(new Move(0, 2, Symbol.X));
            game.makeMove(new Move(1, 2, Symbol.O));
            game.makeMove(new Move(1, 0, Symbol.X));
            game.makeMove(new Move(2, 0, Symbol.O));
            game.makeMove(new Move(1, 1, Symbol.X));
            game.makeMove(new Move(2, 2, Symbol.O));
            game.makeMove(new Move(2, 1, Symbol.X));

            assertThat(game.status()).isEqualTo(GameStatus.DRAW);
            assertThat(game.isFinished()).isTrue();
        }
    }

    @Nested
    @DisplayName("Post-Game Guards")
    class PostGameGuards {

        @Test
        @DisplayName("Making a move on finished game throws IllegalStateException")
        void moveOnFinishedGameShouldThrow() {
            // Finish the game with X winning
            game.makeMove(new Move(0, 0, Symbol.X));
            game.makeMove(new Move(1, 0, Symbol.O));
            game.makeMove(new Move(0, 1, Symbol.X));
            game.makeMove(new Move(1, 1, Symbol.O));
            game.makeMove(new Move(0, 2, Symbol.X)); // X wins

            assertThatThrownBy(() -> game.makeMove(new Move(2, 2, Symbol.O)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("finished");
        }
    }

    @Nested
    @DisplayName("History")
    class History {

        @Test
        @DisplayName("History tracks moves in order")
        void historyShouldTrackMoves() {
            Move m1 = new Move(0, 0, Symbol.X);
            Move m2 = new Move(1, 1, Symbol.O);
            game.makeMove(m1);
            game.makeMove(m2);

            assertThat(game.history()).containsExactly(m1, m2);
        }

        @Test
        @DisplayName("History is unmodifiable")
        void historyShouldBeUnmodifiable() {
            game.makeMove(new Move(0, 0, Symbol.X));
            assertThatThrownBy(() -> game.history().add(new Move(1, 1, Symbol.O)))
                .isInstanceOf(UnsupportedOperationException.class);
        }
    }
}
