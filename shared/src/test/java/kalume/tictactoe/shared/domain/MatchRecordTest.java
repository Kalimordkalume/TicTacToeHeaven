package kalume.tictactoe.shared.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("MatchRecord — Shared DTO (record)")
class MatchRecordTest {

    @Test
    @DisplayName("MatchRecord is a record type")
    void shouldBeRecord() {
        assertThat(MatchRecord.class.isRecord()).isTrue();
    }

    @Test
    @DisplayName("Construction with all fields preserves values")
    void shouldPreserveAllFields() {
        Instant now = Instant.now();
        List<Move> history = List.of(
            new Move(0, 0, Symbol.X),
            new Move(1, 1, Symbol.O)
        );

        MatchRecord record = new MatchRecord("room-1", "Alice", "Bob", "X_WON", history, now);

        assertThat(record.roomId()).isEqualTo("room-1");
        assertThat(record.playerX()).isEqualTo("Alice");
        assertThat(record.playerO()).isEqualTo("Bob");
        assertThat(record.result()).isEqualTo("X_WON");
        assertThat(record.history()).hasSize(2);
        assertThat(record.timestamp()).isEqualTo(now);
    }

    @Test
    @DisplayName("Two records with same data are equal")
    void equalRecordsShouldBeEqual() {
        Instant ts = Instant.parse("2026-01-01T00:00:00Z");
        List<Move> history = List.of(new Move(0, 0, Symbol.X));

        MatchRecord r1 = new MatchRecord("r", "A", "B", "DRAW", history, ts);
        MatchRecord r2 = new MatchRecord("r", "A", "B", "DRAW", history, ts);

        assertThat(r1).isEqualTo(r2);
        assertThat(r1.hashCode()).isEqualTo(r2.hashCode());
    }

    @Test
    @DisplayName("History list is accessible and ordered")
    void historyShouldPreserveOrder() {
        List<Move> history = List.of(
            new Move(0, 0, Symbol.X),
            new Move(0, 1, Symbol.O),
            new Move(1, 1, Symbol.X)
        );
        MatchRecord record = new MatchRecord("r", "A", "B", "X_WON", history, Instant.now());

        assertThat(record.history()).containsExactly(
            new Move(0, 0, Symbol.X),
            new Move(0, 1, Symbol.O),
            new Move(1, 1, Symbol.X)
        );
    }
}
