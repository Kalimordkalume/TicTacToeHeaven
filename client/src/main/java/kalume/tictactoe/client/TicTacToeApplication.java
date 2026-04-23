package kalume.tictactoe.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import kalume.tictactoe.client.application.GameService;
import kalume.tictactoe.client.application.LobbyService;
import kalume.tictactoe.client.application.ServerGateway;
import kalume.tictactoe.client.infrastructure.network.TcpServerGateway;
import kalume.tictactoe.client.ui.GameController;
import kalume.tictactoe.client.ui.LobbyController;
import kalume.tictactoe.client.infrastructure.persistence.SessionStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TicTacToeApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(TicTacToeApplication.class);
    
    private ServerGateway serverGateway;
    private LobbyService lobbyService;
    private GameService gameService;
    private GameController activeGameController;
    private LobbyController lobbyController;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        try {
            // Parse CLI Arguments for Testing Modes
            String profile = getParameters().getNamed().get("profile");
            boolean anonymous = getParameters().getUnnamed().contains("--anonymous");
            
            // Fallback for --profile=value if named doesn't catch it in certain environments
            if (profile == null) {
                for (String arg : getParameters().getRaw()) {
                    if (arg.startsWith("--profile=")) {
                        profile = arg.substring(10);
                    }
                }
            }
            
            SessionStore.configure(profile, anonymous);

            logger.info("Starting Tic-Tac-Toe Heaven Client...");
            
            // Infrastructure & Application Wiring
            serverGateway = new TcpServerGateway();
            lobbyService = new LobbyService(serverGateway);
            gameService = new GameService(serverGateway);

            // UI Setup
            lobbyController = new LobbyController(this, lobbyService, gameService);
            showLobby();

            primaryStage.setTitle("Tic-Tac-Toe Heaven");
            primaryStage.show();

            // Setup listener for server events
            serverGateway.setEventListener(event -> {
                Platform.runLater(() -> gameService.handleServerEvent(event, type -> {
                    if (activeGameController != null) {
                        if (type.startsWith("FINISHED")) {
                            String[] parts = type.split(":", 2);
                            String winner = (parts.length > 1 && !parts[1].isEmpty()) ? parts[1] : "N/A";
                            activeGameController.updateUI("FINISHED", winner);
                        } else {
                            activeGameController.updateUI(type, "");
                        }
                    }
                }));
            });

        } catch (Exception e) {
            logger.error("Failed to start application: {}", e.getMessage(), e);
        }
    }

    public void showLobby() {
        if (lobbyController != null && primaryStage != null) {
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                primaryStage.setScene(new Scene(lobbyController.getView(), 450, 650));
            } else {
                scene.setRoot(lobbyController.getView());
            }
            primaryStage.setTitle("Tic-Tac-Toe Heaven - Lobby");
            // Adjust window size to the lobby content
            primaryStage.sizeToScene();
            
            activeGameController = null; // Clear active game
            lobbyController.refreshUI(); // Ensure visibility of "Return to Game" etc.
        }
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void setGameController(GameController controller) {
        this.activeGameController = controller;
    }

    @Override
    public void stop() {
        try {
            if (gameService != null && gameService.getCurrentRoomId() != null) {
                logger.info("Application closing. Explicitly leaving room {}...", gameService.getCurrentRoomId());
                // Synchronously call leaveRoom (as much as we can, we just want to ensure the command is sent)
                gameService.leaveRoom(res -> {});
                // Give a small delay to ensure the TCP packet is flushed before closing the socket
                Thread.sleep(200);
            }
        } catch (Exception e) {
            logger.warn("Error during graceful shutdown: {}", e.getMessage());
        } finally {
            if (serverGateway != null) {
                serverGateway.disconnect();
            }
            logger.info("Client stopped.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
