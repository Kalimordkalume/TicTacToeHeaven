package kalume.tictactoe.server.loadtest;

import com.fasterxml.jackson.databind.ObjectMapper;
import kalume.tictactoe.server.application.CommandDispatcher;
import kalume.tictactoe.server.application.events.EventBus;
import kalume.tictactoe.server.application.usecases.*;
import kalume.tictactoe.server.domain.MatchRepository;
import kalume.tictactoe.server.infrastructure.network.ConnectionRegistry;
import kalume.tictactoe.server.infrastructure.network.GameServer;
import kalume.tictactoe.server.infrastructure.network.TerminalEventPublisher;
import kalume.tictactoe.server.infrastructure.persistence.inmemory.InMemoryGameRoomRepository;
import kalume.tictactoe.server.infrastructure.persistence.inmemory.InMemoryPlayerRepository;
import kalume.tictactoe.server.infrastructure.persistence.inmemory.InMemorySessionRepository;

import kalume.tictactoe.shared.protocol.CommandType;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration test that boots a real server (no TLS, ephemeral port) and plays
 * complete games using BotPlayer instances over the network.
 */
@DisplayName("Load Test — Bot-Driven Game Sessions")
class LoadTestIT {
    private static final Logger logger = LoggerFactory.getLogger(LoadTestIT.class);

    private GameServer server;
    private Thread serverThread;
    private int serverPort;
    private LoadTestMetrics metrics;

    @BeforeEach
    void bootServer() throws Exception {
        // --- Wire up the server exactly like ServerLauncher, but without TLS ---
        InMemorySessionRepository sessionRepo = new InMemorySessionRepository();
        InMemoryPlayerRepository playerRepo = new InMemoryPlayerRepository();
        InMemoryGameRoomRepository gameRoomRepo = new InMemoryGameRoomRepository();
        EventBus eventBus = new EventBus();
        ConnectionRegistry connectionRegistry = new ConnectionRegistry();
        new TerminalEventPublisher(eventBus, connectionRegistry);

        // No-op MatchRepository (we don't need API persistence in tests)
        MatchRepository matchRepo = (record) -> { /* noop */ };

        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register(CommandType.AUTHENTICATE, new AuthenticateUseCase(sessionRepo, playerRepo));
        dispatcher.register(CommandType.CREATE_GAME, new CreateGameUseCase(sessionRepo, playerRepo, gameRoomRepo));
        dispatcher.register(CommandType.JOIN_GAME, new JoinGameUseCase(sessionRepo, playerRepo, gameRoomRepo, eventBus));
        dispatcher.register(CommandType.MOVE, new MoveUseCase(sessionRepo, gameRoomRepo, matchRepo, eventBus));
        dispatcher.register(CommandType.LIST_GAMES, new ListGamesUseCase(gameRoomRepo));
        dispatcher.register(CommandType.UPDATE_ROOM_NAME, new UpdateRoomNameUseCase(sessionRepo, gameRoomRepo));
        dispatcher.register(CommandType.LEAVE_GAME, new LeaveGameUseCase(gameRoomRepo, matchRepo, connectionRegistry));
        dispatcher.register(CommandType.REMATCH, new RematchUseCase(sessionRepo, gameRoomRepo, eventBus));

        // Ephemeral port (0), no TLS (null)
        server = new GameServer(0, 50, 500, dispatcher, connectionRegistry, sessionRepo, gameRoomRepo, null);
        server.setTestOverrides(5, 1000); // 5s grace, 1s cleanup interval

        serverThread = Thread.ofVirtual().name("test-server").start(server::start);

        // Wait for server to bind to a port
        Thread.sleep(500);
        serverPort = server.getPort();
        logger.info("Test server started on port {}", serverPort);

        metrics = new LoadTestMetrics();
    }

    @AfterEach
    void stopServer() {
        server.stop();
        serverThread.interrupt();
    }

    // ===========================
    // PHASE 1: Single Game
    // ===========================

    @Test
    @DisplayName("Phase 1: Two bots play one complete game end-to-end")
    void singleGameShouldComplete() throws Exception {
        GameSession session = new GameSession(1, "localhost", serverPort, metrics, 1000, 5000);
        session.run(); // runs synchronously in this thread

        logger.info(metrics.snapshot());

        assertThat(metrics.getTotalGamesFinished()).isEqualTo(1);
        assertThat(metrics.getTotalMovesMade()).isBetween(5, 9); // min 5 moves for a win, max 9 for draw
        assertThat(metrics.getConnectionErrors()).isEqualTo(0);
        assertThat(metrics.getMoveErrors()).isEqualTo(0);
    }

    // ===========================
    // PHASE 2: Multiple Pairs
    // ===========================

    @Test
    @DisplayName("Phase 2: 5 concurrent game sessions complete without errors")
    void fiveConcurrentGamesShouldComplete() throws Exception {
        int numSessions = 5;
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        CountDownLatch latch = new CountDownLatch(numSessions);

        for (int i = 0; i < numSessions; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    new GameSession(idx, "localhost", serverPort, metrics, 1000, 5000).run();
                } finally {
                    latch.countDown();
                }
            });
        }

        boolean finished = latch.await(5, TimeUnit.MINUTES);
        executor.shutdown();

        logger.info(metrics.snapshot());

        assertThat(finished).as("All sessions should complete within timeout").isTrue();
        assertThat(metrics.getTotalGamesFinished()).isEqualTo(numSessions);
        assertThat(metrics.getConnectionErrors()).isEqualTo(0);
        assertThat(metrics.getMoveErrors()).isEqualTo(0);
        assertThat(metrics.getActiveGames()).isEqualTo(0);
    }
}
