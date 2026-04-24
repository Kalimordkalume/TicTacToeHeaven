package kalume.tictactoe.server.domain.player;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PlayerAge — Value Object")
class PlayerAgeTest {

    @Nested
    @DisplayName("Valid Construction")
    class ValidConstruction {

        @Test
        @DisplayName("Age 25 is valid")
        void normalAgeShouldSucceed() {
            PlayerAge age = PlayerAge.of(25);
            assertThat(age.value()).isEqualTo(25);
        }

        @Test
        @DisplayName("Age 0 (minimum) is valid")
        void minimumAgeShouldBeValid() {
            PlayerAge age = PlayerAge.of(0);
            assertThat(age.value()).isEqualTo(0);
        }

        @Test
        @DisplayName("Age 150 (maximum) is valid")
        void maximumAgeShouldBeValid() {
            PlayerAge age = PlayerAge.of(150);
            assertThat(age.value()).isEqualTo(150);
        }
    }

    @Nested
    @DisplayName("Invalid Construction")
    class InvalidConstruction {

        @Test
        @DisplayName("Negative age throws PlayerException")
        void negativeAgeShouldThrow() {
            assertThatThrownBy(() -> PlayerAge.of(-1))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("between");
        }

        @Test
        @DisplayName("Age above 150 throws PlayerException")
        void excessiveAgeShouldThrow() {
            assertThatThrownBy(() -> PlayerAge.of(151))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("between");
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two PlayerAge with same value are equal")
        void sameValueShouldBeEqual() {
            assertThat(PlayerAge.of(30)).isEqualTo(PlayerAge.of(30));
            assertThat(PlayerAge.of(30).hashCode()).isEqualTo(PlayerAge.of(30).hashCode());
        }

        @Test
        @DisplayName("Two PlayerAge with different value are not equal")
        void differentValueShouldNotBeEqual() {
            assertThat(PlayerAge.of(20)).isNotEqualTo(PlayerAge.of(30));
        }
    }

    @Test
    @DisplayName("toString() returns age as string")
    void toStringShouldReturnNumericString() {
        assertThat(PlayerAge.of(42).toString()).isEqualTo("42");
    }
}
