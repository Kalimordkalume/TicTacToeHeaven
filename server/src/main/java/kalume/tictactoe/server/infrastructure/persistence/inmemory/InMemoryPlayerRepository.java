package kalume.tictactoe.server.infrastructure.persistence.inmemory;

import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.server.domain.player.PlayerRepository;
import kalume.tictactoe.shared.domain.PlayerId;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe In-Memory implementation of the Player Repository.
 */
public class InMemoryPlayerRepository implements PlayerRepository {
    private final Map<PlayerId, Player> players = new ConcurrentHashMap<>();

    @Override
    public Optional<Player> findById(PlayerId id) {
        return Optional.ofNullable(players.get(id));
    }

    @Override
    public void save(Player player) {
        players.put(player.playerId(), player);
    }
}
