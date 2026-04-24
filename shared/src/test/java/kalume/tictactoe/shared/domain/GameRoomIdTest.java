package kalume.tictactoe.shared.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GameRoomId — Value Object")
class GameRoomIdTest {

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("GameRoomId class is declared final")
        void classShouldBeFinal() {
            assertThat(java.lang.reflect.Modifier.isFinal(GameRoomId.class.getModifiers())).isTrue();
        }
    }

    @Nested
    @DisplayName("Uniqueness")
    class Uniqueness {

        @Test
        @DisplayName("Two random GameRoomIds are different")
        void twoRandomIdsShouldBeDifferent() {
            GameRoomId id1 = GameRoomId.random();
            GameRoomId id2 = GameRoomId.random();
            assertThat(id1).isNotEqualTo(id2);
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two GameRoomIds from the same UUID are equal")
        void fromSameUuidShouldBeEqual() {
            UUID uuid = UUID.randomUUID();
            GameRoomId id1 = GameRoomId.from(uuid);
            GameRoomId id2 = GameRoomId.from(uuid);
            assertThat(id1).isEqualTo(id2);
            assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
        }

        @Test
        @DisplayName("From UUID and from its String representation are equal")
        void fromUuidAndStringShouldBeEqual() {
            UUID uuid = UUID.randomUUID();
            GameRoomId fromUuid = GameRoomId.from(uuid);
            GameRoomId fromString = GameRoomId.from(uuid.toString());
            assertThat(fromUuid).isEqualTo(fromString);
        }

        @Test
        @DisplayName("Two GameRoomIds from the same String are equal")
        void fromSameStringShouldBeEqual() {
            String raw = UUID.randomUUID().toString();
            assertThat(GameRoomId.from(raw)).isEqualTo(GameRoomId.from(raw));
        }
    }

    @Nested
    @DisplayName("Null / Invalid Rejection")
    class Rejection {

        @Test
        @DisplayName("from(UUID) with null throws IllegalArgumentException")
        void fromNullUuidShouldThrow() {
            assertThatThrownBy(() -> GameRoomId.from((UUID) null))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("from(String) with malformed string throws IllegalArgumentException")
        void fromMalformedStringShouldThrow() {
            assertThatThrownBy(() -> GameRoomId.from("not-valid"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid GameRoomId");
        }
    }

    @Test
    @DisplayName("toString() returns the UUID string")
    void toStringShouldReturnUuidRepresentation() {
        UUID uuid = UUID.randomUUID();
        assertThat(GameRoomId.from(uuid).toString()).isEqualTo(uuid.toString());
    }
}
