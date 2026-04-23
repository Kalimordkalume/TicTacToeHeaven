package kalume.tictactoe.server.domain;

/**
 * Interface for persisting match results.
 */
public interface MatchRepository {
    void save(MatchResult result);
}
