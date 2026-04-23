package kalume.tictactoe.client.application;

import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Manages the reconnection logic with exponential backoff.
 */
public class ReconnectionManager {
    private static final Logger logger = LoggerFactory.getLogger(ReconnectionManager.class);
    
    private final LobbyService lobbyService;
    private final ScheduledExecutorService scheduler;
    private final Consumer<Runnable> uiThreadExecutor;
    
    private String host;
    private int port;
    private String playerName;
    private Integer playerAge;
    private String playerEmail;
    private String sessionId;
    
    private int attempt = 0;
    private long startTime;
    private final int maxGraceSeconds = 60;
    private volatile boolean enabled = true;
    
    private Consumer<String> statusListener;

    public ReconnectionManager(LobbyService lobbyService) {
        this(lobbyService, Executors.newSingleThreadScheduledExecutor(), Platform::runLater);
    }

    public ReconnectionManager(LobbyService lobbyService, ScheduledExecutorService scheduler, Consumer<Runnable> uiThreadExecutor) {
        this.lobbyService = lobbyService;
        this.scheduler = scheduler;
        this.uiThreadExecutor = uiThreadExecutor;
    }

    public void setConfig(String host, int port, String playerName, Integer playerAge, String playerEmail) {
        this.host = host;
        this.port = port;
        this.playerName = playerName;
        this.playerAge = playerAge;
        this.playerEmail = playerEmail;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void setStatusListener(Consumer<String> statusListener) {
        this.statusListener = statusListener;
    }

    public void stop() {
        this.enabled = false;
        this.attempt = 0;
        logger.debug("ReconnectionManager stopped manually.");
    }

    public void reset() {
        this.enabled = true;
        this.attempt = 0;
        logger.debug("ReconnectionManager reset for new session.");
    }

    public void startReconnecting() {
        if (!enabled) {
            logger.debug("ReconnectionManager is disabled, skipping reconnection.");
            return;
        }
        if (attempt == 0) {
            startTime = System.currentTimeMillis();
            logger.info("Starting reconnection process for {} on {}:{}", playerName, host, port);
        }
        
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        if (elapsed >= maxGraceSeconds) {
            notifyStatus("Reconnection failed: Timeout reached (60s)");
            return;
        }

        attempt++;
        long delay = (long) Math.min(Math.pow(2, attempt), 10); // Exp backoff up to 10s
        
        notifyStatus("Connection lost. Reconnecting (Attempt " + attempt + ", " + (maxGraceSeconds - elapsed) + "s left)...");
        
        scheduler.schedule(this::tryConnect, delay, TimeUnit.SECONDS);
    }

    private void tryConnect() {
        if (!enabled) return;
        try {
            logger.debug("Reconnection attempt {}...", attempt);
            lobbyService.connect(host, port);
            
            // Re-authenticate with sessionId and profile info
            lobbyService.authenticate(playerName, sessionId, playerAge, playerEmail, response -> {
                if (response.contains("RECOVERED") || response.startsWith("OK")) {
                    logger.info("Reconnection successful!");
                    attempt = 0;
                    notifyStatus("Connected");
                } else {
                    logger.warn("Re-auth failed: {}. Retrying...", response);
                    startReconnecting();
                }
            });
            
        } catch (Exception e) {
            logger.warn("Reconnection attempt {} failed: {}", attempt, e.getMessage());
            startReconnecting();
        }
    }

    private void notifyStatus(String status) {
        if (statusListener != null) {
            uiThreadExecutor.accept(() -> statusListener.accept(status));
        }
    }
}
