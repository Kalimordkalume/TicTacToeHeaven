package kalume.tictactoe.server.domain;

import kalume.tictactoe.server.domain.events.AggregateRoot;
import kalume.tictactoe.server.domain.events.GameFinishedEvent;
import kalume.tictactoe.server.domain.events.GameStartedEvent;
import kalume.tictactoe.server.domain.events.MovePlayedEvent;
import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.shared.domain.*;
import java.util.Optional;

/**
 * Aggregate Root that orchestrates the relationship between players and the game instance.
 */
public class GameRoom extends AggregateRoot {
    private final GameRoomId id;
    private String name;
    private Player player1;
    private Player player2;
    private Game game;
    private RoomStatus status;
    private final java.util.Set<PlayerId> rematchRequests = new java.util.HashSet<>();

    private GameRoom(GameRoomId id, Player host, String name) {
        this.id = id;
        this.player1 = host;
        this.name = name != null && !name.isBlank() ? name : "Unnamed Room";
        this.status = RoomStatus.WAITING_FOR_PLAYER;
        
        // Host is always X
        this.player1.assignSymbol(Symbol.X);
    }

    /**
     * Creates a new game room with the specified host and an optional name.
     */
    public static GameRoom create(Player host, String name) {
        return new GameRoom(GameRoomId.random(), host, name);
    }

    public void updateName(String newName) {
        if (newName != null && !newName.isBlank()) {
            this.name = newName;
        }
    }

    public String name() {
        return name;
    }

    /**
     * Reconstructs a GameRoom from persistence.
     */
    public static GameRoom reconstitute(GameRoomId id, String name, Player p1, Player p2, Game game, RoomStatus status) {
        GameRoom room = new GameRoom(id, p1, name);
        room.player2 = p2;
        room.game = game;
        room.status = status;
        return room;
    }

    /**
     * Allows a second player to join the room and starts the game.
     */
    public synchronized void join(Player guest) {
        ensureWaitingForPlayer();
        
        this.player2 = guest;
        this.player2.assignSymbol(Symbol.O);
        
        this.game = Game.startNew();
        this.status = RoomStatus.PLAYING;

        record(new GameStartedEvent(id, player1, player2));
    }

    /**
     * Processes a move request from a player.
     */
    public synchronized void onMoveRequest(PlayerId requesterId, int row, int col) {
        ensurePlaying();
        
        Player player = getPlayerById(requesterId)
            .orElseThrow(() -> new IllegalStateException("Player not in this room"));

        Move move = new Move(row, col, player.symbol());
        game.makeMove(move);

        record(new MovePlayedEvent(id, requesterId, row, col));

        if (game.isFinished()) {
            this.status = RoomStatus.FINISHED;
            record(new GameFinishedEvent(id, game.status()));
        }
    }

    /**
     * Records a rematch request from a player. 
     * Asymmetric Logic:
     * - First request (Proposal): Only the loser (or anyone in a DRAW) can propose.
     * - Second request (Acceptance): The other player must accept.
     * @return true if the game was restarted, false if still waiting for the other player.
     */
    public synchronized boolean requestRematch(PlayerId requesterId) {
        if (this.status != RoomStatus.FINISHED) {
            throw new IllegalStateException("Cannot request rematch while game is in progress");
        }

        GameStatus gameResult = game.status();
        
        if (rematchRequests.isEmpty()) {
            // First person to request is the PROPOSER.
            // Rule: Winners cannot propose; they must wait for the loser's initiative.
            if (isWinner(requesterId, gameResult)) {
                throw new IllegalStateException("Winners cannot propose rematches. Wait for the opponent to ask!");
            }
        } else {
            // Second person is the ACCEPTER.
            if (rematchRequests.contains(requesterId)) {
                throw new IllegalStateException("You already requested a rematch.");
            }
        }
        
        rematchRequests.add(requesterId);
        
        if (rematchRequests.size() == 2) {
            startNewMatch();
            return true;
        }
        return false;
    }

    private boolean isWinner(PlayerId pid, GameStatus result) {
        if (result == GameStatus.X_WON) return player1.playerId().equals(pid);
        if (result == GameStatus.O_WON) return player2 != null && player2.playerId().equals(pid);
        return false; // DRAW or game not won
    }

    private void startNewMatch() {
        rematchRequests.clear();
        this.game = Game.startNew();
        this.status = RoomStatus.PLAYING;
        
        // Re-use current player roles (Host as X, Guest as O)
        record(new GameStartedEvent(id, player1, player2));
    }

    private void ensureWaitingForPlayer() {
        if (status != RoomStatus.WAITING_FOR_PLAYER) {
            throw new IllegalStateException("Room is not accepting players");
        }
    }

    private void ensurePlaying() {
        if (status != RoomStatus.PLAYING) {
            throw new IllegalStateException("Game is not currently in progress");
        }
    }

    /**
     * Handles a player's intentional exit from the room.
     */
    public synchronized void abandon(PlayerId leaverId) {
        if (this.status == RoomStatus.FINISHED) return;

        if (this.status == RoomStatus.WAITING_FOR_PLAYER) {
            // Room will be destroyed by the caller use case if it stays in this state
            this.status = RoomStatus.FINISHED;
        } else if (this.status == RoomStatus.PLAYING) {
            this.status = RoomStatus.FINISHED;
            
            // The leaver forfeits, so the other player wins
            Symbol winnerSymbol = player1.playerId().equals(leaverId) ? Symbol.O : Symbol.X;
            GameStatus result = (winnerSymbol == Symbol.X) ? GameStatus.X_WON : GameStatus.O_WON;
            
            record(new GameFinishedEvent(id, result));
        }
    }

    public Optional<PlayerId> getOpponentOf(PlayerId pid) {
        if (player1.playerId().equals(pid)) {
            return player2 != null ? Optional.of(player2.playerId()) : Optional.empty();
        }
        if (player2 != null && player2.playerId().equals(pid)) {
            return Optional.of(player1.playerId());
        }
        return Optional.empty();
    }

    private Optional<Player> getPlayerById(PlayerId pid) {
        if (player1.playerId().equals(pid)) return Optional.of(player1);
        if (player2 != null && player2.playerId().equals(pid)) return Optional.of(player2);
        return Optional.empty();
    }

    // --- Getters ---

    public GameRoomId id() {
        return id;
    }

    public Player player1() {
        return player1;
    }

    public Optional<Player> player2() {
        return Optional.ofNullable(player2);
    }

    public Optional<Game> game() {
        return Optional.ofNullable(game);
    }

    public RoomStatus status() {
        return status;
    }
}
