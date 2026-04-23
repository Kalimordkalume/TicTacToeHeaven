package kalume.tictactoe.api.controller;

import kalume.tictactoe.api.entity.MatchEntity;
import kalume.tictactoe.api.repository.JpaMatchRepository;
import kalume.tictactoe.shared.domain.MatchRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/matches")
public class MatchController {
    private static final Logger logger = LoggerFactory.getLogger(MatchController.class);
    private final JpaMatchRepository repository;

    public MatchController(JpaMatchRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MatchEntity> getAllMatches() {
        logger.info("Fetching all matches");
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchEntity> getMatchById(@PathVariable UUID id) {
        logger.info("Fetching match with id: {}", id);
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<String> saveMatch(@RequestBody MatchRecord record) {
        logger.info("Received match result for room: {}", record.roomId());
        try {
            MatchEntity entity = new MatchEntity();
            entity.setId(UUID.randomUUID());
            entity.setRoomId(record.roomId());
            entity.setPlayerX(record.playerX());
            entity.setPlayerO(record.playerO());
            entity.setResult(record.result());
            entity.setTimestamp(record.timestamp());
            
            // Set history directly (Hibernate handles JSONB mapping)
            entity.setHistory(record.history());

            repository.save(entity);
            return ResponseEntity.ok("Match saved successfully");
        } catch (Exception e) {
            logger.error("Error saving match: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Error saving match: " + e.getMessage());
        }
    }
}
