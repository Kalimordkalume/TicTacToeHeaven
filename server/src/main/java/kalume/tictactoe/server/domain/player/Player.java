package kalume.tictactoe.server.domain.player;

import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.Symbol;
import java.util.Objects;

/**
 * Domain Entity representing a player.
 */
public class Player {
    private final PlayerId playerId;
    private PlayerName name;
    private PlayerAge age;
    private PlayerEmail email;
    private Symbol symbol;

    private Player(PlayerId playerId, PlayerName name, PlayerAge age, PlayerEmail email, Symbol symbol) {
        ensureNotNull(playerId, "playerId");
        this.playerId = playerId;
        this.name = name;
        this.age = age;
        this.email = email;
        this.symbol = symbol;
    }

    /**
     * Creates a guest player with only an identity and default values.
     */
    public static Player createGuest(PlayerId id) {
        return new Player(id, PlayerName.createAnonymous(), null, null, Symbol.NONE);
    }

    /**
     * Factory method used to reconstruct a player from a persistence layer.
     */
    public static Player reconstitute(PlayerId id, PlayerName name, PlayerAge age, PlayerEmail email, Symbol symbol) {
        return new Player(id, name, age, email, symbol);
    }

    // --- Mutation Methods (Domain Logic) ---

    public void changeName(PlayerName newName) {
        ensureNotNull(newName, "name");
        this.name = newName;
    }

    public void changeAge(PlayerAge newAge) {
        ensureNotNull(newAge, "age");
        this.age = newAge;
    }

    public void changeEmail(PlayerEmail newEmail) {
        ensureNotNull(newEmail, "email");
        this.email = newEmail;
    }

    public void assignSymbol(Symbol newSymbol) {
        ensureNotNull(newSymbol, "symbol");
        this.symbol = newSymbol;
    }

    private void ensureNotNull(Object field, String fieldName) {
        if (field == null) {
            throw PlayerException.nullPlayerField(fieldName);
        }
    }

    // --- Getters ---

    public PlayerId playerId() {
        return playerId;
    }

    public PlayerName name() {
        return name;
    }

    public PlayerAge age() {
        return age;
    }

    public PlayerEmail email() {
        return email;
    }

    public Symbol symbol() {
        return symbol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player player)) return false;
        return Objects.equals(playerId, player.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId);
    }
}
