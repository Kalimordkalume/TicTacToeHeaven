package kalume.tictactoe.shared.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Move — Value Object (record)")
class MoveTest {

    @Nested
    @DisplayName("Valid Construction")
    class ValidConstruction {

        @ParameterizedTest(name = "Move with symbol {0} should succeed")
        @EnumSource(value = Symbol.class, names = {"X", "O"})
        @DisplayName("Moves with X or O are valid")
        void moveWithValidSymbolShouldSucceed(Symbol symbol) {
            Move move = new Move(0, 0, symbol);
            assertThat(move.symbol()).isEqualTo(symbol);
            assertThat(move.row()).isEqualTo(0);
            assertThat(move.col()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("Invalid Construction")
    class InvalidConstruction {

        @Test
        @DisplayName("Move with Symbol.NONE throws IllegalArgumentException")
        void moveWithNoneShouldThrow() {
            assertThatThrownBy(() -> new Move(0, 0, Symbol.NONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid symbol");
        }

        @Test
        @DisplayName("Move with null symbol throws IllegalArgumentException")
        void moveWithNullShouldThrow() {
            assertThatThrownBy(() -> new Move(0, 0, null))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Immutability (record)")
    class Immutability {

        @Test
        @DisplayName("Move is a record — inherently immutable")
        void moveShouldBeRecord() {
            assertThat(Move.class.isRecord()).isTrue();
        }

        @Test
        @DisplayName("Equal moves have identical hashCode")
        void equalMovesShouldHaveSameHash() {
            Move m1 = new Move(1, 2, Symbol.X);
            Move m2 = new Move(1, 2, Symbol.X);
            assertThat(m1).isEqualTo(m2);
            assertThat(m1.hashCode()).isEqualTo(m2.hashCode());
        }
    }

    @Test
    @DisplayName("Deprecated factory of() delegates to constructor")
    @SuppressWarnings("deprecation")
    void ofFactoryShouldProduceSameResult() {
        Move fromConstructor = new Move(1, 1, Symbol.O);
        Move fromFactory = Move.of(1, 1, Symbol.O);
        assertThat(fromFactory).isEqualTo(fromConstructor);
    }
}
