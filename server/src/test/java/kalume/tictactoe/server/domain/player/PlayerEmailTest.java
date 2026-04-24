package kalume.tictactoe.server.domain.player;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PlayerEmail — Value Object")
class PlayerEmailTest {

    @Nested
    @DisplayName("Valid Construction")
    class ValidConstruction {

        @Test
        @DisplayName("Standard email creates PlayerEmail correctly")
        void validEmailShouldSucceed() {
            PlayerEmail email = PlayerEmail.of("user@example.com");
            assertThat(email.value()).isEqualTo("user@example.com");
        }

        @Test
        @DisplayName("Email with uppercase is normalized to lowercase")
        void uppercaseShouldBeNormalized() {
            PlayerEmail email = PlayerEmail.of("User@EXAMPLE.COM");
            assertThat(email.value()).isEqualTo("user@example.com");
        }

        @Test
        @DisplayName("Email with leading/trailing spaces is trimmed")
        void spacesAreTrimmed() {
            PlayerEmail email = PlayerEmail.of("  user@example.com  ");
            assertThat(email.value()).isEqualTo("user@example.com");
        }
    }

    @Nested
    @DisplayName("Invalid Construction")
    class InvalidConstruction {

        @Test
        @DisplayName("Null email throws PlayerException")
        void nullShouldThrow() {
            assertThatThrownBy(() -> PlayerEmail.of(null))
                .isInstanceOf(PlayerException.class);
        }

        @Test
        @DisplayName("Email without @ throws PlayerException")
        void noAtSignShouldThrow() {
            assertThatThrownBy(() -> PlayerEmail.of("userexample.com"))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("@");
        }

        @Test
        @DisplayName("Email without domain throws PlayerException")
        void noDomainShouldThrow() {
            assertThatThrownBy(() -> PlayerEmail.of("user@"))
                .isInstanceOf(PlayerException.class);
        }

        @Test
        @DisplayName("Email exceeding 255 chars throws PlayerException")
        void tooLongShouldThrow() {
            String longLocal = "a".repeat(250);
            assertThatThrownBy(() -> PlayerEmail.of(longLocal + "@x.com"))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("exceeds maximum");
        }
    }

    @Nested
    @DisplayName("Provider extraction")
    class Provider {

        @Test
        @DisplayName("provider() extracts domain part")
        void providerShouldExtractDomain() {
            PlayerEmail email = PlayerEmail.of("alice@gmail.com");
            assertThat(email.provider()).isEqualTo("gmail.com");
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two identical normalized emails are equal")
        void sameEmailShouldBeEqual() {
            PlayerEmail e1 = PlayerEmail.of("bob@test.com");
            PlayerEmail e2 = PlayerEmail.of("BOB@TEST.COM");
            assertThat(e1).isEqualTo(e2);
            assertThat(e1.hashCode()).isEqualTo(e2.hashCode());
        }

        @Test
        @DisplayName("Different emails are not equal")
        void differentEmailsShouldNotBeEqual() {
            assertThat(PlayerEmail.of("a@b.com")).isNotEqualTo(PlayerEmail.of("c@d.com"));
        }
    }

    @Test
    @DisplayName("toString() returns the normalized email")
    void toStringShouldReturnNormalized() {
        assertThat(PlayerEmail.of("Test@Domain.COM").toString()).isEqualTo("test@domain.com");
    }
}
