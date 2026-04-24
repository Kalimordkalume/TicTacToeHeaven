package kalume.tictactoe.server.loadtest;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Lightweight TCP client that speaks the Tic-Tac-Toe plain text protocol.
 * Manages a socket connection, a writer for commands, and a background reader
 * that classifies incoming lines as either responses or events.
 *
 * <p>Responses (lines starting with "OK", "ERROR", "UNAUTHORIZED", or "MSG_")
 * go to the response queue. Event lines (starting with "EVENT") go to the event queue.
 * The caller can poll each queue independently.</p>
 */
public class FakeClient implements AutoCloseable {
    private final String host;
    private final int port;
    private final LoadTestMetrics metrics;

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private Thread readerThread;
    private volatile boolean running;

    private final BlockingQueue<String> responseQueue = new LinkedBlockingQueue<>();
    private final BlockingQueue<String> eventQueue = new LinkedBlockingQueue<>();

    public FakeClient(String host, int port, LoadTestMetrics metrics) {
        this.host = host;
        this.port = port;
        this.metrics = metrics;
    }

    /**
     * Opens a TCP connection and starts the background reader thread.
     */
    public void connect() throws IOException {
        this.socket = new Socket(host, port);
        this.writer = new PrintWriter(socket.getOutputStream(), true);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.running = true;

        metrics.onConnectionOpened();

        this.readerThread = Thread.ofVirtual().name("fakeclient-reader").start(() -> {
            try {
                String line;
                while (running && (line = reader.readLine()) != null) {
                    if (line.startsWith("EVENT")) {
                        eventQueue.put(line);
                    } else {
                        responseQueue.put(line);
                    }
                }
            } catch (IOException e) {
                if (running) metrics.onConnectionError();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * Sends a raw protocol command to the server.
     */
    public void send(String command) {
        writer.println(command);
    }

    /**
     * Waits for the next response line (non-event) with a timeout.
     * @return the response line, or null if timeout is reached.
     */
    public String awaitResponse(long timeoutMs) throws InterruptedException {
        return responseQueue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Waits for the next event line with a timeout.
     * @return the event line, or null if timeout is reached.
     */
    public String awaitEvent(long timeoutMs) throws InterruptedException {
        return eventQueue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Drains and discards all currently buffered events.
     * Useful after join to skip the GAME_STARTED event before the move loop.
     */
    public void drainEvents() {
        eventQueue.clear();
    }

    /**
     * Checks if there are pending events.
     */
    public boolean hasEvent() {
        return !eventQueue.isEmpty();
    }

    public boolean isConnected() {
        return socket != null && !socket.isClosed() && socket.isConnected();
    }

    @Override
    public void close() {
        running = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // ignore
        }
        if (readerThread != null) {
            readerThread.interrupt();
        }
        metrics.onConnectionClosed();
    }
}
