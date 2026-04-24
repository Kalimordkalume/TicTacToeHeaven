package kalume.tictactoe.shared.protocol;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GameEvent — Protocol (record)")
class GameEventTest {

    @Test
    @DisplayName("GameEvent is a record type")
    void shouldBeRecord() {
        assertThat(GameEvent.class.isRecord()).isTrue();
    }

    @Nested
    @DisplayName("Construction")
    class Construction {

        @Test
        @DisplayName("All fields are preserved after construction")
        void fieldsShouldBePreserved() {
            Instant now = Instant.now();
            Map<String, Object> payload = Map.of("roomId", "abc", "row", 1);

            GameEvent event = new GameEvent("MOVE_MADE", now, payload);

            assertThat(event.type()).isEqualTo("MOVE_MADE");
            assertThat(event.timestamp()).isEqualTo(now);
            assertThat(event.payload()).containsEntry("roomId", "abc");
            assertThat(event.payload()).containsEntry("row", 1);
        }

        @Test
        @DisplayName("Event with empty payload is valid")
        void emptyPayloadShouldBeValid() {
            GameEvent event = new GameEvent("PLAYER_DISCONNECTED", Instant.now(), Map.of());
            assertThat(event.payload()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Equality")
    class Equality {

        @Test
        @DisplayName("Two events with identical data are equal")
        void equalEventsShouldBeEqual() {
            Instant ts = Instant.parse("2026-01-01T00:00:00Z");
            Map<String, Object> payload = Map.of("key", "val");

            GameEvent e1 = new GameEvent("TEST", ts, payload);
            GameEvent e2 = new GameEvent("TEST", ts, payload);

            assertThat(e1).isEqualTo(e2);
            assertThat(e1.hashCode()).isEqualTo(e2.hashCode());
        }

        @Test
        @DisplayName("Events with different types are not equal")
        void differentTypeShouldNotBeEqual() {
            Instant ts = Instant.now();
            GameEvent e1 = new GameEvent("A", ts, Map.of());
            GameEvent e2 = new GameEvent("B", ts, Map.of());
            assertThat(e1).isNotEqualTo(e2);
        }
    }
}
