package kalume.tictactoe.shared.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("SessionId — Value Object")
class SessionIdTest {

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("SessionId class is declared final")
        void classShouldBeFinal() {
            assertThat(java.lang.reflect.Modifier.isFinal(SessionId.class.getModifiers())).isTrue();
        }

        @Test
        @DisplayName("value() returns consistent reference across calls")
        void valueShouldBeConsistentAcrossCalls() {
            SessionId id = SessionId.random();
            assertThat(id.value()).isSameAs(id.value());
        }
    }

    @Nested
    @DisplayName("Uniqueness")
    class Uniqueness {

        @Test
        @DisplayName("Two random SessionIds are different")
        void twoRandomIdsShouldBeDifferent() {
            SessionId id1 = SessionId.random();
            SessionId id2 = SessionId.random();
            assertThat(id1).isNotEqualTo(id2);
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two SessionIds from the same UUID are equal")
        void fromSameUuidShouldBeEqual() {
            UUID uuid = UUID.randomUUID();
            SessionId id1 = SessionId.from(uuid);
            SessionId id2 = SessionId.from(uuid);
            assertThat(id1).isEqualTo(id2);
            assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
        }

        @Test
        @DisplayName("Two SessionIds from the same String are equal")
        void fromSameStringShouldBeEqual() {
            String raw = UUID.randomUUID().toString();
            SessionId id1 = SessionId.from(raw);
            SessionId id2 = SessionId.from(raw);
            assertThat(id1).isEqualTo(id2);
        }

        @Test
        @DisplayName("SessionId from UUID and from its String representation are equal")
        void fromUuidAndFromStringOfSameUuidShouldBeEqual() {
            UUID uuid = UUID.randomUUID();
            SessionId fromUuid = SessionId.from(uuid);
            SessionId fromString = SessionId.from(uuid.toString());
            assertThat(fromUuid).isEqualTo(fromString);
        }
    }

    @Nested
    @DisplayName("Null / Invalid Rejection")
    class Rejection {

        @Test
        @DisplayName("from(UUID) with null throws IllegalArgumentException")
        void fromNullUuidShouldThrow() {
            assertThatThrownBy(() -> SessionId.from((UUID) null))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("from(String) with invalid format throws IllegalArgumentException")
        void fromInvalidStringShouldThrow() {
            assertThatThrownBy(() -> SessionId.from("not-a-uuid"))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    @DisplayName("toString() returns UUID string representation")
    void toStringShouldReturnUuidString() {
        UUID uuid = UUID.randomUUID();
        SessionId id = SessionId.from(uuid);
        assertThat(id.toString()).isEqualTo(uuid.toString());
    }
}
