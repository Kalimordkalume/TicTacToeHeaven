package kalume.tictactoe.server.loadtest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Orchestrates a single complete game between two bots.
 *
 * <p>A GameSession pairs a "host" and a "guest" bot, coordinates their lifecycle
 * (connect → auth → create/join → play → finish), and reports timing to
 * the shared {@link LoadTestMetrics}.</p>
 */
public class GameSession implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(GameSession.class);

    private final int sessionIndex;
    private final String host;
    private final int port;
    private final LoadTestMetrics metrics;
    private final int minDelayMs;
    private final int maxDelayMs;

    public GameSession(int sessionIndex, String host, int port,
                       LoadTestMetrics metrics, int minDelayMs, int maxDelayMs) {
        this.sessionIndex = sessionIndex;
        this.host = host;
        this.port = port;
        this.metrics = metrics;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
    }

    @Override
    public void run() {
        String hostName = "Bot_Host_" + sessionIndex;
        String guestName = "Bot_Guest_" + sessionIndex;

        try (FakeClient hostClient = new FakeClient(host, port, metrics);
             FakeClient guestClient = new FakeClient(host, port, metrics)) {

            // 1. Connect both
            hostClient.connect();
            guestClient.connect();

            BotPlayer hostBot = new BotPlayer(hostClient, hostName, metrics, minDelayMs, maxDelayMs);
            BotPlayer guestBot = new BotPlayer(guestClient, guestName, metrics, minDelayMs, maxDelayMs);

            // 2. Authenticate both
            if (!hostBot.authenticate()) {
                logger.error("[Session {}] Host '{}' failed to authenticate", sessionIndex, hostName);
                return;
            }
            if (!guestBot.authenticate()) {
                logger.error("[Session {}] Guest '{}' failed to authenticate", sessionIndex, guestName);
                return;
            }

            // 3. Host creates room
            String roomId = hostBot.createRoom();
            if (roomId == null) {
                logger.error("[Session {}] Host failed to create room", sessionIndex);
                return;
            }
            logger.info("[Session {}] Room created: {}", sessionIndex, roomId);

            // 4. Guest joins room
            if (!guestBot.joinRoom(roomId)) {
                logger.error("[Session {}] Guest failed to join room {}", sessionIndex, roomId);
                return;
            }

            // 5. Both wait for GAME_STARTED
            // Run in parallel using virtual threads
            var hostStartFuture = Thread.ofVirtual().start(() -> {
                try { hostBot.waitForGameStart(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            if (!guestBot.waitForGameStart()) {
                logger.error("[Session {}] Guest did not receive GAME_STARTED", sessionIndex);
                return;
            }
            hostStartFuture.join();

            logger.info("[Session {}] Game started — {} (X) vs {} (O)", sessionIndex, hostName, guestName);
            metrics.onGameStarted();

            // 6. Play the game — both bots play concurrently
            long gameStart = System.currentTimeMillis();
            
            final String[] results = new String[2];
            Thread hostThread = Thread.ofVirtual().start(() -> {
                try { results[0] = hostBot.playGame(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            Thread guestThread = Thread.ofVirtual().start(() -> {
                try { results[1] = guestBot.playGame(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            
            hostThread.join();
            guestThread.join();

            long gameDuration = System.currentTimeMillis() - gameStart;
            metrics.onGameFinished(gameDuration);

            String result = results[0] != null ? results[0] : results[1];
            logger.info("[Session {}] Game finished: {} (duration: {}ms)", sessionIndex, result, gameDuration);

        } catch (Exception e) {
            logger.error("[Session {}] Unexpected error: {}", sessionIndex, e.getMessage(), e);
            metrics.onConnectionError();
        }
    }
}
