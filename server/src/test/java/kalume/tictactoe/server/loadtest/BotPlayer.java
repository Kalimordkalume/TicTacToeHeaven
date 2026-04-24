package kalume.tictactoe.server.loadtest;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Autonomous bot that uses a {@link FakeClient} to play a complete Tic-Tac-Toe game
 * against another bot through the real server.
 *
 * <p>A BotPlayer handles the full lifecycle: authenticate → create/join room → play
 * moves with human-like delays → handle game end.</p>
 *
 * <p>The bot maintains a local copy of the board to pick valid moves and reacts
 * to server events (MOVE_PLAYED, GAME_FINISHED) through the FakeClient's event queue.</p>
 */
public class BotPlayer {
    private final FakeClient client;
    private final String name;
    private final LoadTestMetrics metrics;
    private final int minDelayMs;
    private final int maxDelayMs;

    private String sessionId;
    private String playerId;
    private String roomId;
    private char mySymbol; // 'X' or 'O'
    private final char[][] board = new char[3][3]; // ' ' = empty

    private static final long RESPONSE_TIMEOUT_MS = 15_000;
    private static final long EVENT_TIMEOUT_MS = 30_000;

    /** Small delay after sending/receiving to let the server finish broadcasting. */
    private static final long PROTOCOL_SETTLE_MS = 200;

    public BotPlayer(FakeClient client, String name, LoadTestMetrics metrics,
                     int minDelayMs, int maxDelayMs) {
        this.client = client;
        this.name = name;
        this.metrics = metrics;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
        resetBoard();
    }

    // --- Phase 1: Authentication ---

    /**
     * Authenticates with the server and captures sessionId/playerId.
     * @return true if authenticated successfully.
     */
    public boolean authenticate() throws InterruptedException {
        client.send("AUTH " + name);
        String response = client.awaitResponse(RESPONSE_TIMEOUT_MS);

        if (response == null || !response.contains("OK")) {
            metrics.onAuthError();
            return false;
        }

        // Parse: "OK  | sessionId:<uuid> | playerId:<uuid>"
        this.sessionId = extractValue(response, "sessionId:");
        this.playerId = extractValue(response, "playerId:");
        metrics.onAuthenticated();
        return true;
    }

    // --- Phase 2A: Create Room (Host) ---

    /**
     * Creates a game room and returns the room ID.
     * Used by the "host" bot in a pair.
     */
    public String createRoom() throws InterruptedException {
        client.send("CREATE");
        String response = client.awaitResponse(RESPONSE_TIMEOUT_MS);

        if (response == null || !response.contains("OK")) {
            return null;
        }

        this.roomId = extractValue(response, "roomId:");
        this.mySymbol = 'X'; // Host is always X
        return roomId;
    }

    // --- Phase 2B: Join Room (Guest) ---

    /**
     * Joins an existing room and waits for the GAME_STARTED event.
     * Used by the "guest" bot in a pair.
     */
    public boolean joinRoom(String targetRoomId) throws InterruptedException {
        this.roomId = targetRoomId;
        client.send("JOIN " + targetRoomId);
        String response = client.awaitResponse(RESPONSE_TIMEOUT_MS);

        if (response == null || !response.contains("OK")) {
            return false;
        }

        this.mySymbol = 'O'; // Guest is always O
        return true;
    }

    // --- Phase 3: Play the game ---

    /**
     * Waits for the GAME_STARTED event. Both host and guest should call this
     * after create/join to synchronize on the game beginning.
     * @return true if GAME_STARTED was received.
     */
    public boolean waitForGameStart() throws InterruptedException {
        // Consume events until we get GAME_STARTED for OUR room or timeout
        long deadline = System.currentTimeMillis() + EVENT_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            String event = client.awaitEvent(Math.max(1, deadline - System.currentTimeMillis()));
            if (event == null) return false;
            if (event.contains("GAME_STARTED") && (roomId == null || event.contains(roomId))) {
                resetBoard();
                return true;
            }
        }
        return false;
    }

    /**
     * Plays the game loop: make moves when it's my turn, listen for opponent moves,
     * until GAME_FINISHED is received.
     *
     * @return the game result string (e.g., "X_WON", "O_WON", "DRAW"), or null on error.
     */
    public String playGame() throws InterruptedException {
        // X always goes first
        boolean myTurn = (mySymbol == 'X');

        while (true) {
            if (myTurn) {
                // Simulate human thinking delay
                humanDelay();

                int[] move = pickRandomFreeCell();
                if (move == null) return "ERROR_NO_FREE_CELL";

                client.send("MOVE " + roomId + " " + move[0] + " " + move[1]);
                String moveResponse = client.awaitResponse(RESPONSE_TIMEOUT_MS);

                if (moveResponse == null) return "ERROR_TIMEOUT";

                if (moveResponse.contains("ERROR")) {
                    metrics.onMoveError();
                    // Wait for opponent event instead of retrying immediately
                    myTurn = false;
                    continue;
                }

                metrics.onMoveMade();
                board[move[0]][move[1]] = mySymbol;
                myTurn = false;

                // Let the server finish broadcasting before processing the next event
                Thread.sleep(PROTOCOL_SETTLE_MS);
            }

            // Wait for the next event (either MOVE_PLAYED from opponent or GAME_FINISHED)
            String event = client.awaitEvent(EVENT_TIMEOUT_MS);
            if (event == null) return "ERROR_TIMEOUT";

            // Filter: only process events for OUR room
            if (roomId != null && !event.contains(roomId)) {
                // Event from another room — ignore and keep waiting
                continue;
            }

            if (event.contains("GAME_FINISHED")) {
                return extractFinishResult(event);
            }

            if (event.contains("MOVE_PLAYED") || event.contains("MOVE_MADE")) {
                // Parse the move and update local board
                int row = parseIntValue(event, "row:");
                int col = parseIntValue(event, "col:");
                String symbol = extractValue(event, "symbol:");
                if (row >= 0 && col >= 0 && symbol != null && !symbol.isEmpty()) {
                    board[row][col] = symbol.charAt(0);
                }

                // If the move was from the opponent, it's now my turn
                char movedSymbol = symbol != null && !symbol.isEmpty() ? symbol.charAt(0) : '?';
                if (movedSymbol != mySymbol) {
                    myTurn = true;
                    // Let the server stabilize before we act on the turn change
                    Thread.sleep(PROTOCOL_SETTLE_MS);
                }
                // If it was my own move being echoed back, stay waiting
            }
        }
    }

    // --- Helpers ---

    private void humanDelay() throws InterruptedException {
        int delay = ThreadLocalRandom.current().nextInt(minDelayMs, maxDelayMs + 1);
        Thread.sleep(delay);
    }

    private int[] pickRandomFreeCell() {
        // Collect all free cells
        int[][] free = new int[9][2];
        int count = 0;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == ' ') {
                    free[count][0] = r;
                    free[count][1] = c;
                    count++;
                }
            }
        }
        if (count == 0) return null;
        int idx = ThreadLocalRandom.current().nextInt(count);
        return free[idx];
    }

    private void resetBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = ' ';
            }
        }
    }

    private String extractFinishResult(String event) {
        // Try to extract "type:GAME_FINISHED" result from payload
        String winner = extractValue(event, "winner:");
        if (winner != null && !winner.isEmpty()) return winner;
        String status = extractValue(event, "finalStatus:");
        if (status != null && !status.isEmpty()) return status;
        String reason = extractValue(event, "reason:");
        if (reason != null && !reason.isEmpty()) return reason;
        return "FINISHED";
    }

    /**
     * Extracts a value following a key like "roomId:" from a pipe-delimited line.
     * Handles both "key:value" and " key:value" patterns.
     */
    private static String extractValue(String line, String key) {
        int idx = line.indexOf(key);
        if (idx < 0) return null;
        int start = idx + key.length();
        int end = line.indexOf(" |", start);
        if (end < 0) end = line.indexOf("|", start);
        if (end < 0) end = line.length();
        return line.substring(start, end).trim();
    }

    private static int parseIntValue(String line, String key) {
        String val = extractValue(line, key);
        if (val == null) return -1;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // --- Accessors ---

    public String getSessionId() { return sessionId; }
    public String getRoomId() { return roomId; }
    public String getName() { return name; }
}
