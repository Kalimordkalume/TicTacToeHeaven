package kalume.tictactoe.server.application.usecases;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.domain.PlayerId;
import kalume.tictactoe.shared.domain.SessionId;
import kalume.tictactoe.server.application.session.Session;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.player.Player;
import kalume.tictactoe.server.domain.player.PlayerRepository;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Use Case responsible for establishing a new authenticated session for a player.
 */
public class AuthenticateUseCase implements UseCase {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticateUseCase.class);
    private final SessionRepository sessionRepository;
    private final PlayerRepository playerRepository;

    public AuthenticateUseCase(SessionRepository sessionRepository, PlayerRepository playerRepository) {
        this.sessionRepository = sessionRepository;
        this.playerRepository = playerRepository;
    }

    @Override
    public CommandResponse execute(CommandRequest request, SessionId sessionId) {
        String providedIdStr = request.getPayload().get("sessionId");
        Session existingSession = null;

        if (providedIdStr != null) {
            try {
                SessionId providedId = SessionId.from(providedIdStr);
                existingSession = sessionRepository.findById(providedId).orElse(null);
            } catch (Exception e) {
                // Invalid ID format, ignore and create new
            }
        }

        Session session;
        if (existingSession != null) {
            session = existingSession;
            if (session.isConnected()) {
                logger.info("Player {} is taking over existing session {}", request.getPayload().get("name"), session.sessionId());
            } else {
                logger.info("Player {} recovered session {}", request.getPayload().get("name"), session.sessionId());
            }
            session.setConnected(true);
            session.touch();
        } else {
            SessionId actualSessionId = SessionId.random();
            PlayerId playerId = PlayerId.newId();
            session = new Session(actualSessionId, playerId);
            sessionRepository.save(session);
            
            // New players start as guests, then get refined below
            Player player = Player.createGuest(playerId);
            playerRepository.save(player);
            
            logger.info("New session/player created for {}: {}", request.getPayload().get("name"), session.sessionId());
        }

        String name = request.getPayload().getOrDefault("name", "Guest_" + session.sessionId().toString().substring(0, 4));
        String ageStr = request.getPayload().get("age");
        String emailStr = request.getPayload().get("email");

        try {
            // Refine player profile with optional info
            Player player = playerRepository.findById(session.playerId())
                .orElseThrow(() -> new IllegalStateException("Player not found for session"));

            player.changeName(kalume.tictactoe.server.domain.player.PlayerName.of(name));

            if (ageStr != null && !ageStr.isBlank()) {
                player.changeAge(kalume.tictactoe.server.domain.player.PlayerAge.of(Integer.parseInt(ageStr)));
            }

            if (emailStr != null && !emailStr.isBlank()) {
                player.changeEmail(kalume.tictactoe.server.domain.player.PlayerEmail.of(emailStr));
            }

            playerRepository.save(player);
            logger.info("Player profile updated/created for {}: age={}, email={}", name, ageStr, emailStr);
        } catch (Exception e) {
            logger.warn("Authentication failed due to invalid player data: {}", e.getMessage());
            return CommandResponse.error("Invalid profile data: " + e.getMessage());
        }

        // Prepare response
        Map<String, String> payload = new HashMap<>();
        payload.put("sessionId", session.sessionId().toString());
        payload.put("playerId", session.playerId().value().toString());
        payload.put("name", name);
        payload.put("status", existingSession != null ? "RECOVERED" : "AUTHENTICATED");
        payload.put("message", existingSession != null ? 
            "Welcome back, " + name + "!" : 
            "Welcome to Tic-Tac-Toe Heaven, " + name + "!");

        return CommandResponse.ok(payload);
    }
}
