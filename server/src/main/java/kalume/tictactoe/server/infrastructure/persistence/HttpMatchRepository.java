package kalume.tictactoe.server.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import kalume.tictactoe.server.domain.MatchRepository;
import kalume.tictactoe.server.domain.MatchResult;
import kalume.tictactoe.shared.domain.MatchRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Implementation of MatchRepository that sends match results to a remote API via HTTP.
 */
public class HttpMatchRepository implements MatchRepository {
    private static final Logger logger = LoggerFactory.getLogger(HttpMatchRepository.class);
    
    private final String apiUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public HttpMatchRepository(String apiUrl, ObjectMapper objectMapper) {
        this.apiUrl = apiUrl;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public void save(MatchResult result) {
        try {
            // Convert Domain object to Shared DTO
            MatchRecord record = new MatchRecord(
                result.roomId().toString(),
                result.playerX().name().toString(),
                result.playerO().name().toString(),
                result.result().name(),
                result.history(),
                result.timestamp()
            );

            String jsonBody = objectMapper.writeValueAsString(record);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "/matches"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            logger.info("Sending match result to API: {}", apiUrl);
            
            // Sending asynchrounously to avoid blocking the game engine
            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        logger.info("Match saved successfully in API");
                    } else {
                        logger.error("API failed to save match: {} - {}", response.statusCode(), response.body());
                    }
                })
                .exceptionally(ex -> {
                    logger.error("Failed to communicate with API: {}", ex.getMessage());
                    return null;
                });

        } catch (Exception e) {
            logger.error("Error preparing match result for API: {}", e.getMessage());
        }
    }
}
