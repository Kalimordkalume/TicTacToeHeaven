package kalume.tictactoe.server.domain.player;

import kalume.tictactoe.shared.domain.PlayerId;
import java.util.Optional;

/**
 * Repository interface for Player persistence.
 */
public interface PlayerRepository {
    Optional<Player> findById(PlayerId id);
    void save(Player player);
}
