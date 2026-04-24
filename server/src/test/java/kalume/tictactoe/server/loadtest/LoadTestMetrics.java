package kalume.tictactoe.server.loadtest;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe, real-time metrics tracker for the load testing infrastructure.
 * Tracks active sessions, completed games, errors, and timing statistics.
 */
public class LoadTestMetrics {
    private final Instant startTime = Instant.now();

    // --- Connection Metrics ---
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final AtomicInteger totalConnectionsOpened = new AtomicInteger(0);
    private final AtomicInteger connectionErrors = new AtomicInteger(0);

    // --- Session Metrics ---
    private final AtomicInteger activeSessions = new AtomicInteger(0);
    private final AtomicInteger totalAuthenticated = new AtomicInteger(0);
    private final AtomicInteger authErrors = new AtomicInteger(0);

    // --- Room/Game Metrics ---
    private final AtomicInteger activeGames = new AtomicInteger(0);
    private final AtomicInteger totalGamesStarted = new AtomicInteger(0);
    private final AtomicInteger totalGamesFinished = new AtomicInteger(0);
    private final AtomicInteger totalMovesMade = new AtomicInteger(0);
    private final AtomicInteger moveErrors = new AtomicInteger(0);

    // --- Timing Metrics (in ms) ---
    private final AtomicLong totalGameDurationMs = new AtomicLong(0);
    private final AtomicLong shortestGameMs = new AtomicLong(Long.MAX_VALUE);
    private final AtomicLong longestGameMs = new AtomicLong(0);

    // --- Connection lifecycle ---

    public void onConnectionOpened() {
        activeConnections.incrementAndGet();
        totalConnectionsOpened.incrementAndGet();
    }

    public void onConnectionClosed() {
        activeConnections.decrementAndGet();
    }

    public void onConnectionError() {
        connectionErrors.incrementAndGet();
    }

    // --- Session lifecycle ---

    public void onAuthenticated() {
        activeSessions.incrementAndGet();
        totalAuthenticated.incrementAndGet();
    }

    public void onSessionClosed() {
        activeSessions.decrementAndGet();
    }

    public void onAuthError() {
        authErrors.incrementAndGet();
    }

    // --- Game lifecycle ---

    public void onGameStarted() {
        activeGames.incrementAndGet();
        totalGamesStarted.incrementAndGet();
    }

    public void onGameFinished(long durationMs) {
        activeGames.decrementAndGet();
        totalGamesFinished.incrementAndGet();
        totalGameDurationMs.addAndGet(durationMs);
        shortestGameMs.updateAndGet(current -> Math.min(current, durationMs));
        longestGameMs.updateAndGet(current -> Math.max(current, durationMs));
    }

    public void onMoveMade() {
        totalMovesMade.incrementAndGet();
    }

    public void onMoveError() {
        moveErrors.incrementAndGet();
    }

    // --- Snapshot ---

    /**
     * Returns a human-readable snapshot of the current metrics.
     */
    public String snapshot() {
        Duration elapsed = Duration.between(startTime, Instant.now());
        long finishedGames = totalGamesFinished.get();
        double avgGameMs = finishedGames > 0 ? (double) totalGameDurationMs.get() / finishedGames : 0;
        long shortest = shortestGameMs.get() == Long.MAX_VALUE ? 0 : shortestGameMs.get();

        return String.format("""
            ╔══════════════════════════════════════════════╗
            ║         LOAD TEST METRICS SNAPSHOT           ║
            ╠══════════════════════════════════════════════╣
            ║ Elapsed:          %s                        
            ╠══════════════════════════════════════════════╣
            ║ CONNECTIONS                                  ║
            ║   Active:         %-6d  Total: %-6d       
            ║   Errors:         %-6d                      
            ╠══════════════════════════════════════════════╣
            ║ SESSIONS                                     ║
            ║   Active:         %-6d  Authenticated: %-6d
            ║   Auth Errors:    %-6d                      
            ╠══════════════════════════════════════════════╣
            ║ GAMES                                        ║
            ║   Active:         %-6d                      
            ║   Started:        %-6d  Finished: %-6d    
            ║   Total Moves:    %-6d  Move Errors: %-6d 
            ╠══════════════════════════════════════════════╣
            ║ TIMING (finished games)                      ║
            ║   Avg:            %-8.0f ms                 
            ║   Shortest:       %-8d ms                 
            ║   Longest:        %-8d ms                 
            ╚══════════════════════════════════════════════╝
            """,
            formatDuration(elapsed),
            activeConnections.get(), totalConnectionsOpened.get(),
            connectionErrors.get(),
            activeSessions.get(), totalAuthenticated.get(),
            authErrors.get(),
            activeGames.get(),
            totalGamesStarted.get(), totalGamesFinished.get(),
            totalMovesMade.get(), moveErrors.get(),
            avgGameMs, shortest, longestGameMs.get()
        );
    }

    private static String formatDuration(Duration d) {
        long s = d.getSeconds();
        return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    // --- Accessors for assertions in tests ---

    public int getActiveConnections() { return activeConnections.get(); }
    public int getTotalGamesFinished() { return totalGamesFinished.get(); }
    public int getTotalMovesMade() { return totalMovesMade.get(); }
    public int getConnectionErrors() { return connectionErrors.get(); }
    public int getMoveErrors() { return moveErrors.get(); }
    public int getActiveGames() { return activeGames.get(); }
}
