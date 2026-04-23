package kalume.tictactoe.server.infrastructure.persistence.inmemory;

import kalume.tictactoe.server.domain.MatchRepository;
import kalume.tictactoe.server.domain.MatchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Placeholder repository for match history. 
 * Currently logs result to the console, to be replaced by a Spring Boot service.
 */
public class InMemoryMatchRepository implements MatchRepository {
    private static final Logger logger = LoggerFactory.getLogger(InMemoryMatchRepository.class);

    @Override
    public void save(MatchResult result) {
        logger.info(">>> MATCH PERSISTENCE PLACEHOLDER TARGETED <<<");
        logger.info("Match completed in Room: {}", result.roomId());
        logger.info("Player X (Host): {}", result.playerX().name());
        logger.info("Player O (Guest): {}", result.playerO().name());
        logger.info("Result: {}", result.result());
        logger.info("--- TRACEABLE MOVE HISTORY ---");
        
        result.history().forEach(move -> {
            String playerName = (move.symbol() == kalume.tictactoe.shared.domain.Symbol.X) 
                ? result.playerX().name().toString() 
                : result.playerO().name().toString();
            
            logger.info("{} planted {} at coordinate ({},{})", 
                playerName, move.symbol(), move.row(), move.col());
        });
        
        logger.info("--- END OF HISTORY ---");
        logger.info("Timestamp: {}", result.timestamp());
        logger.info(">>> END OF MATCH RECORD <<<");
    }
}
