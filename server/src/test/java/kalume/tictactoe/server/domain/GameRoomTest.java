package kalume.tictactoe.server.domain;

import kalume.tictactoe.server.domain.events.DomainEvent;
import kalume.tictactoe.server.domain.events.GameFinishedEvent;
import kalume.tictactoe.server.domain.events.GameStartedEvent;
import kalume.tictactoe.server.domain.events.MovePlayedEvent;
import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.server.domain.player.PlayerName;
import kalume.tictactoe.shared.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GameRoom — Aggregate Root")
class GameRoomTest {

    private Player host;
    private Player guest;
    private GameRoom room;

    @BeforeEach
    void setUp() {
        host = Player.createGuest(PlayerId.newId());
        host.changeName(PlayerName.of("Alice"));
        guest = Player.createGuest(PlayerId.newId());
        guest.changeName(PlayerName.of("Bob"));
        room = GameRoom.create(host, "Test Room");
    }

    @Nested
    @DisplayName("Creation")
    class Creation {

        @Test
        @DisplayName("New room is in WAITING_FOR_PLAYER state")
        void shouldBeWaiting() {
            assertThat(room.status()).isEqualTo(RoomStatus.WAITING_FOR_PLAYER);
        }

        @Test
        @DisplayName("Host is assigned symbol X")
        void hostShouldBeX() {
            assertThat(host.symbol()).isEqualTo(Symbol.X);
        }

        @Test
        @DisplayName("Room preserves its name")
        void shouldPreserveName() {
            assertThat(room.name()).isEqualTo("Test Room");
        }

        @Test
        @DisplayName("Null name defaults to 'Unnamed Room'")
        void nullNameShouldDefault() {
            GameRoom unnamed = GameRoom.create(Player.createGuest(PlayerId.newId()), null);
            assertThat(unnamed.name()).isEqualTo("Unnamed Room");
        }

        @Test
        @DisplayName("Blank name defaults to 'Unnamed Room'")
        void blankNameShouldDefault() {
            GameRoom unnamed = GameRoom.create(Player.createGuest(PlayerId.newId()), "   ");
            assertThat(unnamed.name()).isEqualTo("Unnamed Room");
        }

        @Test
        @DisplayName("No game exists before a guest joins")
        void gameShouldBeEmpty() {
            assertThat(room.game()).isEmpty();
        }

        @Test
        @DisplayName("player2 is empty before join")
        void player2ShouldBeEmpty() {
            assertThat(room.player2()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Join")
    class Join {

        @Test
        @DisplayName("Guest joins and game starts (PLAYING)")
        void joinShouldStartGame() {
            room.join(guest);
            assertThat(room.status()).isEqualTo(RoomStatus.PLAYING);
            assertThat(room.game()).isPresent();
            assertThat(room.player2()).isPresent();
        }

        @Test
        @DisplayName("Guest is assigned symbol O")
        void guestShouldBeO() {
            room.join(guest);
            assertThat(guest.symbol()).isEqualTo(Symbol.O);
        }

        @Test
        @DisplayName("Join emits GameStartedEvent")
        void joinShouldEmitEvent() {
            room.join(guest);
            List<DomainEvent> events = room.pullDomainEvents();
            assertThat(events).hasSize(1);
            assertThat(events.getFirst()).isInstanceOf(GameStartedEvent.class);

            GameStartedEvent event = (GameStartedEvent) events.getFirst();
            assertThat(event.getHost().playerId()).isEqualTo(host.playerId());
            assertThat(event.getGuest().playerId()).isEqualTo(guest.playerId());
        }

        @Test
        @DisplayName("Joining a room that is PLAYING throws IllegalStateException")
        void joinWhilePlayingShouldThrow() {
            room.join(guest);
            Player third = Player.createGuest(PlayerId.newId());
            assertThatThrownBy(() -> room.join(third))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not accepting");
        }
    }

    @Nested
    @DisplayName("onMoveRequest")
    class MoveRequests {

        @BeforeEach
        void startGame() {
            room.join(guest);
            room.pullDomainEvents(); // clear GameStartedEvent
        }

        @Test
        @DisplayName("Valid move by host (X) on first turn succeeds")
        void validMoveShouldSucceed() {
            assertThatNoException().isThrownBy(
                () -> room.onMoveRequest(host.playerId(), 0, 0)
            );
        }

        @Test
        @DisplayName("Move emits MovePlayedEvent")
        void moveShouldEmitEvent() {
            room.onMoveRequest(host.playerId(), 1, 1);
            List<DomainEvent> events = room.pullDomainEvents();
            assertThat(events).hasSize(1);
            assertThat(events.getFirst()).isInstanceOf(MovePlayedEvent.class);

            MovePlayedEvent event = (MovePlayedEvent) events.getFirst();
            assertThat(event.getRow()).isEqualTo(1);
            assertThat(event.getCol()).isEqualTo(1);
            assertThat(event.getPlayerId()).isEqualTo(host.playerId());
        }

        @Test
        @DisplayName("Unknown player throws IllegalStateException")
        void unknownPlayerShouldThrow() {
            PlayerId stranger = PlayerId.newId();
            assertThatThrownBy(() -> room.onMoveRequest(stranger, 0, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not in this room");
        }

        @Test
        @DisplayName("Winning move emits GameFinishedEvent and sets FINISHED")
        void winningMoveShouldFinishGame() {
            // X plays: (0,0), (0,1), (0,2) → wins row 0
            room.onMoveRequest(host.playerId(), 0, 0);
            room.onMoveRequest(guest.playerId(), 1, 0);
            room.onMoveRequest(host.playerId(), 0, 1);
            room.onMoveRequest(guest.playerId(), 1, 1);
            room.pullDomainEvents(); // clear move events

            room.onMoveRequest(host.playerId(), 0, 2); // Winning move!

            assertThat(room.status()).isEqualTo(RoomStatus.FINISHED);

            List<DomainEvent> events = room.pullDomainEvents();
            // Should have MovePlayedEvent + GameFinishedEvent
            assertThat(events).hasSize(2);
            assertThat(events.get(1)).isInstanceOf(GameFinishedEvent.class);

            GameFinishedEvent finished = (GameFinishedEvent) events.get(1);
            assertThat(finished.getFinalStatus()).isEqualTo(GameStatus.X_WON);
        }
    }

    @Nested
    @DisplayName("requestRematch")
    class Rematch {

        @BeforeEach
        void finishGame() {
            room.join(guest);
            // X wins row 0
            room.onMoveRequest(host.playerId(), 0, 0);
            room.onMoveRequest(guest.playerId(), 1, 0);
            room.onMoveRequest(host.playerId(), 0, 1);
            room.onMoveRequest(guest.playerId(), 1, 1);
            room.onMoveRequest(host.playerId(), 0, 2);
            room.pullDomainEvents(); // clear
        }

        @Test
        @DisplayName("Loser (O/guest) can propose rematch")
        void loserCanPropose() {
            boolean restarted = room.requestRematch(guest.playerId());
            assertThat(restarted).isFalse(); // waiting for opponent
        }

        @Test
        @DisplayName("Winner (X/host) CANNOT propose rematch")
        void winnerCannotPropose() {
            assertThatThrownBy(() -> room.requestRematch(host.playerId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Winners cannot propose");
        }

        @Test
        @DisplayName("Both players accept → game restarts")
        void bothAcceptShouldRestart() {
            room.requestRematch(guest.playerId()); // loser proposes
            boolean restarted = room.requestRematch(host.playerId()); // winner accepts
            assertThat(restarted).isTrue();
            assertThat(room.status()).isEqualTo(RoomStatus.PLAYING);
        }

        @Test
        @DisplayName("Same player requesting twice throws")
        void duplicateRequestShouldThrow() {
            room.requestRematch(guest.playerId());
            assertThatThrownBy(() -> room.requestRematch(guest.playerId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already requested");
        }

        @Test
        @DisplayName("Rematch while PLAYING throws")
        void rematchWhilePlayingShouldThrow() {
            room.requestRematch(guest.playerId());
            room.requestRematch(host.playerId()); // game restarts
            // Now we are PLAYING again
            assertThatThrownBy(() -> room.requestRematch(host.playerId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("in progress");
        }

        @Test
        @DisplayName("Rematch emits GameStartedEvent")
        void rematchShouldEmitStartEvent() {
            room.requestRematch(guest.playerId());
            room.requestRematch(host.playerId());
            List<DomainEvent> events = room.pullDomainEvents();
            assertThat(events).anySatisfy(e ->
                assertThat(e).isInstanceOf(GameStartedEvent.class)
            );
        }
    }

    @Nested
    @DisplayName("Rematch in DRAW")
    class RematchDraw {

        @BeforeEach
        void finishWithDraw() {
            room.join(guest);
            // Draw: X O X / X X O / O X O
            room.onMoveRequest(host.playerId(), 0, 0);  // X
            room.onMoveRequest(guest.playerId(), 0, 1);  // O
            room.onMoveRequest(host.playerId(), 0, 2);  // X
            room.onMoveRequest(guest.playerId(), 1, 2);  // O
            room.onMoveRequest(host.playerId(), 1, 0);  // X
            room.onMoveRequest(guest.playerId(), 2, 0);  // O
            room.onMoveRequest(host.playerId(), 1, 1);  // X
            room.onMoveRequest(guest.playerId(), 2, 2);  // O
            room.onMoveRequest(host.playerId(), 2, 1);  // X → DRAW
            room.pullDomainEvents();
        }

        @Test
        @DisplayName("In a DRAW, either player can propose rematch")
        void eitherPlayerCanProposeInDraw() {
            // Host (X) proposing should NOT throw — it's a draw, no winner
            assertThatNoException().isThrownBy(
                () -> room.requestRematch(host.playerId())
            );
        }
    }

    @Nested
    @DisplayName("Abandon")
    class Abandon {

        @Test
        @DisplayName("Abandon while WAITING_FOR_PLAYER → FINISHED")
        void abandonWhileWaitingShouldFinish() {
            room.abandon(host.playerId());
            assertThat(room.status()).isEqualTo(RoomStatus.FINISHED);
        }

        @Test
        @DisplayName("Abandon while PLAYING → FINISHED with opponent as winner")
        void abandonWhilePlayingShouldAwardOpponent() {
            room.join(guest);
            room.pullDomainEvents();

            room.abandon(host.playerId()); // host (X) leaves → O wins

            assertThat(room.status()).isEqualTo(RoomStatus.FINISHED);
            List<DomainEvent> events = room.pullDomainEvents();
            assertThat(events).hasSize(1);

            GameFinishedEvent event = (GameFinishedEvent) events.getFirst();
            assertThat(event.getFinalStatus()).isEqualTo(GameStatus.O_WON);
        }

        @Test
        @DisplayName("Abandon while FINISHED is silently ignored")
        void abandonWhileFinishedShouldBeNoop() {
            room.join(guest);
            // Finish the game
            room.onMoveRequest(host.playerId(), 0, 0);
            room.onMoveRequest(guest.playerId(), 1, 0);
            room.onMoveRequest(host.playerId(), 0, 1);
            room.onMoveRequest(guest.playerId(), 1, 1);
            room.onMoveRequest(host.playerId(), 0, 2); // X wins
            room.pullDomainEvents();

            room.abandon(guest.playerId());
            // No additional events should be emitted
            assertThat(room.pullDomainEvents()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getOpponentOf")
    class OpponentLookup {

        @Test
        @DisplayName("Returns guest's ID when queried with host's ID")
        void shouldReturnGuestForHost() {
            room.join(guest);
            assertThat(room.getOpponentOf(host.playerId()))
                .isPresent()
                .contains(guest.playerId());
        }

        @Test
        @DisplayName("Returns host's ID when queried with guest's ID")
        void shouldReturnHostForGuest() {
            room.join(guest);
            assertThat(room.getOpponentOf(guest.playerId()))
                .isPresent()
                .contains(host.playerId());
        }

        @Test
        @DisplayName("Returns empty when only host exists")
        void shouldBeEmptyWhenNoGuest() {
            assertThat(room.getOpponentOf(host.playerId())).isEmpty();
        }

        @Test
        @DisplayName("Returns empty for unknown player ID")
        void shouldBeEmptyForStranger() {
            room.join(guest);
            assertThat(room.getOpponentOf(PlayerId.newId())).isEmpty();
        }
    }

    @Nested
    @DisplayName("Domain Events (AggregateRoot)")
    class Events {

        @Test
        @DisplayName("pullDomainEvents() drains the event list")
        void pullShouldDrainEvents() {
            room.join(guest);
            List<DomainEvent> first = room.pullDomainEvents();
            assertThat(first).isNotEmpty();

            List<DomainEvent> second = room.pullDomainEvents();
            assertThat(second).isEmpty();
        }

        @Test
        @DisplayName("pullDomainEvents() returns unmodifiable list")
        void pullShouldReturnUnmodifiable() {
            room.join(guest);
            List<DomainEvent> events = room.pullDomainEvents();
            assertThatThrownBy(() -> events.add(null))
                .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("updateName")
    class UpdateName {

        @Test
        @DisplayName("updateName with valid name updates the room name")
        void validNameShouldUpdate() {
            room.updateName("Arena of Doom");
            assertThat(room.name()).isEqualTo("Arena of Doom");
        }

        @Test
        @DisplayName("updateName with null does not change the name")
        void nullShouldNotChange() {
            room.updateName(null);
            assertThat(room.name()).isEqualTo("Test Room");
        }

        @Test
        @DisplayName("updateName with blank does not change the name")
        void blankShouldNotChange() {
            room.updateName("   ");
            assertThat(room.name()).isEqualTo("Test Room");
        }
    }
}
