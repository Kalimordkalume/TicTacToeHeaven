package kalume.tictactoe.server.app_bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import kalume.tictactoe.server.application.CommandDispatcher;
import kalume.tictactoe.shared.protocol.CommandType;
import kalume.tictactoe.server.application.events.EventBus;
import kalume.tictactoe.server.application.usecases.*;
import kalume.tictactoe.server.infrastructure.network.GameServer;
import kalume.tictactoe.server.infrastructure.config.ConfigLoader;
import kalume.tictactoe.server.infrastructure.config.ServerConfig;
import kalume.tictactoe.server.infrastructure.network.ConnectionRegistry;
import kalume.tictactoe.server.infrastructure.network.TerminalEventPublisher;
import kalume.tictactoe.server.infrastructure.persistence.inmemory.InMemoryGameRoomRepository;
import kalume.tictactoe.server.infrastructure.persistence.inmemory.InMemoryPlayerRepository;
import kalume.tictactoe.server.infrastructure.persistence.inmemory.InMemorySessionRepository;
import kalume.tictactoe.server.infrastructure.network.KeyStoreGenerator;
import kalume.tictactoe.server.infrastructure.network.SslContextFactory;
import kalume.tictactoe.server.domain.MatchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerLauncher {
    private static final Logger logger = LoggerFactory.getLogger(ServerLauncher.class);

    public static void main(String[] args) {
        logger.info("Initializing Tic-Tac-Toe Heaven Server...");
        String apiUrl = System.getenv("API_URL");
        if (apiUrl == null) apiUrl = "http://localhost:8080";
        
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        
        MatchRepository matchRepo = new kalume.tictactoe.server.infrastructure.persistence.HttpMatchRepository(apiUrl, mapper);

        // 2. Load Configuration
        ServerConfig config = ConfigLoader.loadServerConfig();

        // 3. Initialize Domain Repositories
        InMemorySessionRepository sessionRepo = new InMemorySessionRepository();
        InMemoryPlayerRepository playerRepo = new InMemoryPlayerRepository();
        InMemoryGameRoomRepository gameRoomRepo = new InMemoryGameRoomRepository();

        // 4. Initialize Event System
        EventBus eventBus = new EventBus();
        ConnectionRegistry connectionRegistry = new ConnectionRegistry();
        
        // Bridge events to terminal clients
        new TerminalEventPublisher(eventBus, connectionRegistry);

        // 5. Initialize Use Cases & Command Dispatcher
        CommandDispatcher dispatcher = new CommandDispatcher();
        
        dispatcher.register(CommandType.AUTHENTICATE, new AuthenticateUseCase(sessionRepo, playerRepo));
        dispatcher.register(CommandType.CREATE_GAME, new CreateGameUseCase(sessionRepo, playerRepo, gameRoomRepo));
        dispatcher.register(CommandType.JOIN_GAME, new JoinGameUseCase(sessionRepo, playerRepo, gameRoomRepo, eventBus));
        dispatcher.register(CommandType.MOVE, new MoveUseCase(sessionRepo, gameRoomRepo, matchRepo, eventBus));
        dispatcher.register(CommandType.LIST_GAMES, new ListGamesUseCase(gameRoomRepo));
        dispatcher.register(CommandType.UPDATE_ROOM_NAME, new UpdateRoomNameUseCase(sessionRepo, gameRoomRepo));
        dispatcher.register(CommandType.LEAVE_GAME, new LeaveGameUseCase(gameRoomRepo, matchRepo, connectionRegistry));
        dispatcher.register(CommandType.REMATCH, new RematchUseCase(sessionRepo, gameRoomRepo, eventBus));

        // 6. Initialize SSL
        javax.net.ssl.SSLContext sslContext = null;
        try {
            KeyStoreGenerator.ensureKeyStoreExists();
            sslContext = SslContextFactory.createServerContext(
                KeyStoreGenerator.getKeystorePath(), 
                KeyStoreGenerator.getPassword()
            );
        } catch (Exception e) {
            logger.error("CRITICAL: Failed to initialize SSL. Server cannot start securely.", e);
            System.exit(1);
        }

        // 7. Start TCP Server
        GameServer server = new GameServer(
                config.getPort(),
                config.getBacklogSize(),
                config.getMaxConnections(),
                dispatcher,
                connectionRegistry,
                sessionRepo,
                gameRoomRepo,
                sslContext
        );

        server.start();
    }
}
