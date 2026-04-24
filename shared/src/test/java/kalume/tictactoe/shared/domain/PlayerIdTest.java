package kalume.tictactoe.shared.domain;

import kalume.tictactoe.shared.domain.exceptions.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PlayerId — Value Object")
class PlayerIdTest {

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("PlayerId class is declared final")
        void classShouldBeFinal() {
            assertThat(java.lang.reflect.Modifier.isFinal(PlayerId.class.getModifiers())).isTrue();
        }
    }

    @Nested
    @DisplayName("Uniqueness")
    class Uniqueness {

        @Test
        @DisplayName("Two newId() calls produce different PlayerIds")
        void twoNewIdsShouldBeDifferent() {
            PlayerId id1 = PlayerId.newId();
            PlayerId id2 = PlayerId.newId();
            assertThat(id1).isNotEqualTo(id2);
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two PlayerIds from the same UUID are equal")
        void fromSameUuidShouldBeEqual() {
            UUID uuid = UUID.randomUUID();
            PlayerId id1 = PlayerId.from(uuid);
            PlayerId id2 = PlayerId.from(uuid);
            assertThat(id1).isEqualTo(id2);
            assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
        }

        @Test
        @DisplayName("Two PlayerIds from the same String are equal")
        void fromSameStringShouldBeEqual() {
            String raw = UUID.randomUUID().toString();
            PlayerId id1 = PlayerId.from(raw);
            PlayerId id2 = PlayerId.from(raw);
            assertThat(id1).isEqualTo(id2);
        }
    }

    @Nested
    @DisplayName("Null / Invalid Rejection")
    class Rejection {

        @Test
        @DisplayName("from(UUID) with null throws DomainException")
        void fromNullUuidShouldThrow() {
            assertThatThrownBy(() -> PlayerId.from((UUID) null))
                .isInstanceOf(DomainException.class);
        }

        @Test
        @DisplayName("from(String) with invalid format throws DomainException")
        void fromInvalidStringShouldThrow() {
            assertThatThrownBy(() -> PlayerId.from("invalid"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("not a valid player ID");
        }
    }
}
