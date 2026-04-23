package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.server.application.CommandDispatcher;
import kalume.tictactoe.server.application.session.SessionRepository;
import kalume.tictactoe.server.domain.GameRoomRepository;
import kalume.tictactoe.server.infrastructure.SessionCleanupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * The main server entry point.
 * Listens for TCP connections and spawns ClientHandlers.
 */
public class GameServer {
    private static final Logger logger = LoggerFactory.getLogger(GameServer.class);
    
    private Integer port;
    private final Integer backlogSize;
    private final Integer maxConnections;
    private final CommandDispatcher dispatcher;
    private final ConnectionRegistry connectionRegistry;
    private final SessionRepository sessionRepository;
    private final GameRoomRepository gameRoomRepository;
    private final ExecutorService executorService;
    private final Semaphore connectionSemaphore;
    private final javax.net.ssl.SSLContext sslContext;
    private boolean running = false;
    
    // For testing overrides
    private Integer testGraceSeconds = null;
    private Integer testCleanupIntervalMs = null;

    public GameServer(int port, int backlogSize, int maxConnections, 
                      CommandDispatcher dispatcher, ConnectionRegistry connectionRegistry, 
                      SessionRepository sessionRepository, GameRoomRepository gameRoomRepository,
                      javax.net.ssl.SSLContext sslContext) {
        this.port = port;
        this.backlogSize = backlogSize;
        this.maxConnections = maxConnections;
        this.dispatcher = dispatcher;
        this.connectionRegistry = connectionRegistry;
        this.sessionRepository = sessionRepository;
        this.gameRoomRepository = gameRoomRepository;
        this.sslContext = sslContext;
        this.connectionSemaphore = new Semaphore(maxConnections);
        // Using Java Virtual Threads for high scalability (Java 21+)
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
    }
    
    public void setTestOverrides(int graceSeconds, int cleanupIntervalMs) {
        this.testGraceSeconds = graceSeconds;
        this.testCleanupIntervalMs = cleanupIntervalMs;
    }

    public void start() {
        running = true;
        
        // Start the background session cleanup service
        SessionCleanupService cleanupService;
        if (testGraceSeconds != null && testCleanupIntervalMs != null) {
            cleanupService = new SessionCleanupService(sessionRepository, connectionRegistry, gameRoomRepository, testGraceSeconds, testCleanupIntervalMs);
        } else {
            cleanupService = new SessionCleanupService(sessionRepository, connectionRegistry, gameRoomRepository);
        }
        executorService.submit(cleanupService);

        try (ServerSocket serverSocket = createServerSocket()) {
            this.port = serverSocket.getLocalPort();
            logger.info("Tic-Tac-Toe Server started on port {} (SSL: {})", port, sslContext != null);
            
            while (running) {
                Socket socket = serverSocket.accept();
                
                if (connectionSemaphore.tryAcquire()) {
                    ClientHandler handler = new ClientHandler(socket, dispatcher, connectionRegistry, sessionRepository, gameRoomRepository) {
                        @Override
                        public void run() {
                            try {
                                super.run();
                            } finally {
                                connectionSemaphore.release();
                            }
                        }
                    };
                    executorService.submit(handler);
                } else {
                    executorService.submit(() -> {
                        logger.warn("Max connections reached ({}). Rejecting connection from {}", maxConnections, socket.getRemoteSocketAddress());
                        try (socket) {
                            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                            out.println("ERROR Server busy. Max connections reached.");
                        } catch (IOException e) {
                            logger.debug("Failed to send rejection message: {}", e.getMessage());
                        }
                    });
                }
            }
        } catch (IOException e) {
            if (running) {
                logger.error("Server error: {}", e.getMessage());
            }
        } finally {
            stop();
        }
    }

    public void stop() {
        running = false;
        executorService.shutdown();
        logger.info("Server stopped.");
    }

    public int getPort() {
        return port;
    }

    private ServerSocket createServerSocket() throws IOException {
        if (sslContext != null) {
            return sslContext.getServerSocketFactory().createServerSocket(port, backlogSize);
        } else {
            return new ServerSocket(port, backlogSize);
        }
    }
}
