package kalume.tictactoe.server.domain.player;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PlayerName — Value Object")
class PlayerNameTest {

    @Nested
    @DisplayName("Valid Construction")
    class ValidConstruction {

        @Test
        @DisplayName("Valid name creates PlayerName correctly")
        void validNameShouldSucceed() {
            PlayerName name = PlayerName.of("Abraham");
            assertThat(name.value()).isEqualTo("Abraham");
        }

        @Test
        @DisplayName("Name at minimum length (3 chars) is valid")
        void minimumLengthShouldBeValid() {
            PlayerName name = PlayerName.of("Bob");
            assertThat(name.value()).isEqualTo("Bob");
        }

        @Test
        @DisplayName("Name at maximum length (100 chars) is valid")
        void maximumLengthShouldBeValid() {
            String longName = "A".repeat(100);
            PlayerName name = PlayerName.of(longName);
            assertThat(name.value()).hasSize(100);
        }

        @Test
        @DisplayName("createAnonymous() produces 'Anonymous'")
        void anonymousShouldHaveCorrectValue() {
            PlayerName name = PlayerName.createAnonymous();
            assertThat(name.value()).isEqualTo("Anonymous");
        }
    }

    @Nested
    @DisplayName("Invalid Construction")
    class InvalidConstruction {

        @Test
        @DisplayName("Null name throws PlayerException")
        void nullShouldThrow() {
            assertThatThrownBy(() -> PlayerName.of(null))
                .isInstanceOf(PlayerException.class);
        }

        @Test
        @DisplayName("Blank name throws PlayerException")
        void blankShouldThrow() {
            assertThatThrownBy(() -> PlayerName.of("   "))
                .isInstanceOf(PlayerException.class);
        }

        @Test
        @DisplayName("Empty string throws PlayerException")
        void emptyShouldThrow() {
            assertThatThrownBy(() -> PlayerName.of(""))
                .isInstanceOf(PlayerException.class);
        }

        @Test
        @DisplayName("Name shorter than 3 chars throws PlayerException")
        void tooShortShouldThrow() {
            assertThatThrownBy(() -> PlayerName.of("AB"))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("below minimum");
        }

        @Test
        @DisplayName("Name longer than 100 chars throws PlayerException")
        void tooLongShouldThrow() {
            String tooLong = "A".repeat(101);
            assertThatThrownBy(() -> PlayerName.of(tooLong))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("exceeds maximum");
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two PlayerNames with same value are equal")
        void sameValueShouldBeEqual() {
            assertThat(PlayerName.of("Alice")).isEqualTo(PlayerName.of("Alice"));
        }

        @Test
        @DisplayName("Two PlayerNames with different value are not equal")
        void differentValueShouldNotBeEqual() {
            assertThat(PlayerName.of("Alice")).isNotEqualTo(PlayerName.of("Bob"));
        }
    }

    @Test
    @DisplayName("toString() returns the name value")
    void toStringShouldReturnValue() {
        assertThat(PlayerName.of("Kalume").toString()).isEqualTo("Kalume");
    }
}
