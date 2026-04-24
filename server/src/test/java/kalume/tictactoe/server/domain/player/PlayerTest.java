package kalume.tictactoe.server.domain.player;

import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.Symbol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Player — Domain Entity")
class PlayerTest {

    private PlayerId id;
    private Player player;

    @BeforeEach
    void setUp() {
        id = PlayerId.newId();
        player = Player.createGuest(id);
    }

    @Nested
    @DisplayName("Guest Creation")
    class GuestCreation {

        @Test
        @DisplayName("createGuest() has name 'Anonymous'")
        void guestShouldHaveAnonymousName() {
            assertThat(player.name().value()).isEqualTo("Anonymous");
        }

        @Test
        @DisplayName("createGuest() has symbol NONE")
        void guestShouldHaveNoneSymbol() {
            assertThat(player.symbol()).isEqualTo(Symbol.NONE);
        }

        @Test
        @DisplayName("createGuest() with null PlayerId throws PlayerException")
        void guestWithNullIdShouldThrow() {
            assertThatThrownBy(() -> Player.createGuest(null))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("playerId");
        }
    }

    @Nested
    @DisplayName("Mutation Methods")
    class Mutation {

        @Test
        @DisplayName("changeName() updates the name")
        void changeNameShouldUpdate() {
            player.changeName(PlayerName.of("Abraham"));
            assertThat(player.name().value()).isEqualTo("Abraham");
        }

        @Test
        @DisplayName("changeName(null) throws PlayerException")
        void changeNameNullShouldThrow() {
            assertThatThrownBy(() -> player.changeName(null))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("name");
        }

        @Test
        @DisplayName("changeAge() updates the age")
        void changeAgeShouldUpdate() {
            player.changeAge(PlayerAge.of(25));
            assertThat(player.age().value()).isEqualTo(25);
        }

        @Test
        @DisplayName("changeAge(null) throws PlayerException")
        void changeAgeNullShouldThrow() {
            assertThatThrownBy(() -> player.changeAge(null))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("age");
        }

        @Test
        @DisplayName("changeEmail() updates the email")
        void changeEmailShouldUpdate() {
            player.changeEmail(PlayerEmail.of("test@test.com"));
            assertThat(player.email().value()).isEqualTo("test@test.com");
        }

        @Test
        @DisplayName("changeEmail(null) throws PlayerException")
        void changeEmailNullShouldThrow() {
            assertThatThrownBy(() -> player.changeEmail(null))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("email");
        }

        @Test
        @DisplayName("assignSymbol() sets the symbol")
        void assignSymbolShouldSet() {
            player.assignSymbol(Symbol.X);
            assertThat(player.symbol()).isEqualTo(Symbol.X);
        }

        @Test
        @DisplayName("assignSymbol(null) throws PlayerException")
        void assignSymbolNullShouldThrow() {
            assertThatThrownBy(() -> player.assignSymbol(null))
                .isInstanceOf(PlayerException.class)
                .hasMessageContaining("symbol");
        }
    }

    @Nested
    @DisplayName("Identity Equality")
    class Identity {

        @Test
        @DisplayName("Two players with same PlayerId are equal")
        void sameIdShouldBeEqual() {
            Player other = Player.reconstitute(id, PlayerName.of("Other"), null, null, Symbol.O);
            assertThat(player).isEqualTo(other);
            assertThat(player.hashCode()).isEqualTo(other.hashCode());
        }

        @Test
        @DisplayName("Two players with different PlayerId are not equal even with same name")
        void differentIdShouldNotBeEqual() {
            Player other = Player.createGuest(PlayerId.newId());
            assertThat(player).isNotEqualTo(other);
        }
    }
}
