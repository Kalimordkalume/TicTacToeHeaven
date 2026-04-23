package kalume.tictactoe.client.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kalume.tictactoe.client.TicTacToeApplication;
import kalume.tictactoe.client.application.GameService;
import kalume.tictactoe.client.application.LobbyService;
import kalume.tictactoe.client.application.ReconnectionManager;
import kalume.tictactoe.client.domain.GameRoom;
import kalume.tictactoe.client.infrastructure.config.ClientConfig;
import kalume.tictactoe.client.infrastructure.network.utils.ProtocolParser;
import kalume.tictactoe.client.infrastructure.persistence.SessionStore;
import kalume.tictactoe.shared.domain.Symbol;

public class LobbyController {
    private final LobbyService lobbyService;
    private final GameService gameService;
    private final ReconnectionManager reconnectionManager;
    
    private final VBox view;
    private final TextField nameField = new TextField("Player_" + (int)(Math.random()*1000));
    private final TextField ageField = new TextField();
    private final TextField emailField = new TextField();
    private final ClientConfig config = new ClientConfig();
    private final ListView<GameRoom> roomListView = new ListView<>();
    private final Label statusLabel = new Label("Disconnected");

    private final TicTacToeApplication app;

    private final Button connectBtn = new Button("Connect & Auth");
    private final Button disconnectBtn = new Button("Disconnect");
    private final Button createBtn = new Button("Create Game");
    private final Button joinBtn = new Button("Join Selected");
    private final Button returnToGameBtn = new Button("Return to Active Game");

    public LobbyController(TicTacToeApplication app, LobbyService lobbyService, GameService gameService) {
        this.app = app;
        this.lobbyService = lobbyService;
        this.gameService = gameService;
        this.reconnectionManager = new ReconnectionManager(lobbyService);
        this.view = createView();
        
        setupReconnection();
        tryRestoreSession();
        
        // Setup a timer to refresh rooms every 5 seconds
        Thread timerThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                    if (view.getScene() != null && view.getScene().getWindow() != null && view.getScene().getWindow().isShowing()) {
                        Platform.runLater(this::refreshRooms);
                    }
                } catch (InterruptedException e) { break; }
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();
    }

    /**
     * Attempts to restore a previously saved session from disk.
     * If a session is found, pre-fills the name field and auto-connects.
     */
    private void tryRestoreSession() {
        SessionStore.SavedSession saved = SessionStore.load();
        if (saved != null) {
            nameField.setText(saved.playerName());
            statusLabel.setText("Saved session found. Reconnecting...");
            statusLabel.setStyle("-fx-text-fill: #3498db;");
            
            try {
                String host = config.getHost();
                int port = config.getPort();
                reconnectionManager.setConfig(host, port, saved.playerName(), saved.playerAge(), saved.playerEmail());
                reconnectionManager.setSessionId(saved.sessionId());
                
                if (saved.playerAge() != null) ageField.setText(saved.playerAge().toString());
                if (saved.playerEmail() != null) emailField.setText(saved.playerEmail());

                lobbyService.connect(host, port);
                lobbyService.authenticate(saved.playerName(), saved.sessionId(), saved.playerAge(), saved.playerEmail(), response -> {
                    Platform.runLater(() -> {
                        if (response.startsWith("OK") || response.contains("RECOVERED")) {
                            statusLabel.setText("Session restored! Welcome back, " + saved.playerName() + ".");
                            statusLabel.setStyle("-fx-text-fill: #2ecc71;");
                            // Refresh the sessionId in case the server issued a new one
                            String newSid = ProtocolParser.extractValue(response, "sessionId");
                            if (!newSid.isEmpty()) {
                                reconnectionManager.setSessionId(newSid);
                                SessionStore.save(newSid, saved.playerName(), saved.playerAge(), saved.playerEmail());
                            }
                            setConnectedState(true);
                            refreshRooms();
                        } else {
                            // Session expired on server - clear it and prompt fresh login
                            SessionStore.clear();
                            statusLabel.setText("Previous session expired. Please connect.");
                            statusLabel.setStyle("-fx-text-fill: #e67e22;");
                        }
                    });
                });
            } catch (Exception e) {
                statusLabel.setText("Could not restore session: " + e.getMessage());
            }
        }
    }

    private void setupReconnection() {
        lobbyService.setConnectionListener(connected -> {
            if (!connected) {
                reconnectionManager.startReconnecting();
            } else {
                Platform.runLater(() -> statusLabel.setText("Connected"));
            }
        });
        
        reconnectionManager.setStatusListener(status -> {
            Platform.runLater(() -> {
                statusLabel.setText(status);
                if (status.contains("Timeout")) {
                    setConnectedState(false);
                }
            });
        });
    }

    private VBox createView() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #2c3e50;");
        root.setPrefSize(450, 650);

        Label title = new Label("Tic-Tac-Toe Lobby");
        title.setStyle("-fx-font-size: 24; -fx-text-fill: white; -fx-font-weight: bold;");

        VBox form = new VBox(10);
        
        VBox nameBox = new VBox(5);
        nameBox.getChildren().addAll(
            new Label("Name:") {{ setStyle("-fx-text-fill: #bdc3c7;"); }}, nameField
        );

        // Optional profile fields in a TitledPane (Expandable)
        VBox profileContent = new VBox(8);
        profileContent.setPadding(new Insets(10));
        profileContent.setStyle("-fx-background-color: #34495e;");
        
        ageField.setPromptText("Age (Optional)");
        ageField.setStyle("-fx-background-color: #1a252f; -fx-text-fill: white;");
        // Numeric filter for age
        ageField.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*")) ageField.setText(newV.replaceAll("[^\\d]", ""));
        });

        emailField.setPromptText("Email (Optional)");
        emailField.setStyle("-fx-background-color: #1a252f; -fx-text-fill: white;");
        
        profileContent.getChildren().addAll(
            new Label("Age:") {{ setStyle("-fx-text-fill: #bdc3c7;"); }}, ageField,
            new Label("Email:") {{ setStyle("-fx-text-fill: #bdc3c7;"); }}, emailField
        );

        TitledPane profilePane = new TitledPane("Optional Profile Details", profileContent);
        profilePane.setExpanded(false);
        profilePane.setAnimated(true);
        profilePane.setStyle("-fx-text-fill: #ecf0f1;");
        // Custom styling for TitledPane is harder in pure code, but we set basic colors
        
        form.getChildren().addAll(nameBox, profilePane);

        // Connect / Disconnect row
        connectBtn.setMaxWidth(Double.MAX_VALUE);
        connectBtn.setOnAction(e -> handleConnect());

        disconnectBtn.setMaxWidth(Double.MAX_VALUE);
        disconnectBtn.setDisable(true);
        disconnectBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        disconnectBtn.setOnAction(e -> handleDisconnect());

        HBox connectionRow = new HBox(8, connectBtn, disconnectBtn);
        HBox.setHgrow(connectBtn, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(disconnectBtn, javafx.scene.layout.Priority.ALWAYS);

        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setDisable(true);
        createBtn.setOnAction(e -> handleCreate());

        joinBtn.setDisable(true);
        joinBtn.setMaxWidth(Double.MAX_VALUE);
        joinBtn.setOnAction(e -> handleJoin());

        returnToGameBtn.setMaxWidth(Double.MAX_VALUE);
        returnToGameBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        returnToGameBtn.setOnAction(e -> switchToGame());
        returnToGameBtn.setVisible(false);
        returnToGameBtn.setManaged(false);

        statusLabel.setStyle("-fx-text-fill: #e67e22;");

        roomListView.setCellFactory(lv -> new ListCell<GameRoom>() {
            @Override
            protected void updateItem(GameRoom item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox container = new VBox(2);
                    Label nameLabel = new Label(item.getFriendlyName());
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ecf0f1; -fx-font-size: 14;");
                    
                    Label detailsLabel = new Label(item.getShortId() + " • " + item.getStatus().replace("_", " "));
                    detailsLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11;");
                    
                    container.getChildren().addAll(nameLabel, detailsLabel);
                    setGraphic(container);
                    setStyle("-fx-background-color: transparent; -fx-padding: 8;");
                }
            }
        });
        
        roomListView.setStyle("-fx-background-color: #34495e; -fx-control-inner-background: #34495e; -fx-background-insets: 0;");

        root.getChildren().addAll(
            title, form, connectionRow, returnToGameBtn,
            new Label("Available Rooms:") {{ setStyle("-fx-text-fill: white;"); }},
            roomListView, joinBtn, createBtn, statusLabel
        );

        roomListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            joinBtn.setDisable(newVal == null || !lobbyService.isConnected());
        });

        return root;
    }

    /**
     * Switches UI elements between connected and disconnected states.
     */
    private void setConnectedState(boolean connected) {
        connectBtn.setDisable(connected);
        disconnectBtn.setDisable(!connected);
        createBtn.setDisable(!connected);
        nameField.setDisable(connected);
        joinBtn.setDisable(!connected || roomListView.getSelectionModel().getSelectedItem() == null);
        
        boolean inGame = gameService.getCurrentRoomId() != null;
        returnToGameBtn.setVisible(connected && inGame);
        returnToGameBtn.setManaged(connected && inGame);
    }

    public void refreshUI() {
        Platform.runLater(() -> setConnectedState(lobbyService.isConnected()));
    }

    private void refreshRooms() {
        if (!lobbyService.isConnected()) return;
        lobbyService.listRooms(rooms -> {
            Platform.runLater(() -> {
                roomListView.setItems(javafx.collections.FXCollections.observableArrayList(rooms));
            });
        });
    }

    private void handleConnect() {
        try {
            reconnectionManager.reset();
            connectBtn.setDisable(true);
            String host = config.getHost();
            int port = config.getPort();
            String name = nameField.getText();
            String ageStr = ageField.getText();
            String email = emailField.getText();
            Integer age = (ageStr == null || ageStr.isEmpty()) ? null : Integer.parseInt(ageStr);
            
            reconnectionManager.setConfig(host, port, name, age, email);
            
            lobbyService.connect(host, port);
            lobbyService.authenticate(name, age, email, response -> {
                Platform.runLater(() -> {
                    if (response.startsWith("OK")) {
                        statusLabel.setText("Authenticated!");
                        statusLabel.setStyle("-fx-text-fill: #2ecc71;");
                        
                        // Extract Session ID and persist it
                        String sid = ProtocolParser.extractValue(response, "sessionId");
                        reconnectionManager.setSessionId(sid);
                        SessionStore.save(sid, name, age, email);
                        
                        setConnectedState(true);
                        refreshRooms();
                    } else {
                        connectBtn.setDisable(false);
                        statusLabel.setText(response);
                        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    }
                });
            });
        } catch (Exception e) {
            connectBtn.setDisable(false);
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void handleDisconnect() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Disconnect");
        alert.setHeaderText("Are you sure you want to disconnect?");
        alert.setContentText("Your session will be cleared and you will need to reconnect.");

        alert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                // Stop the reconnection manager to prevent it from trying to restore
                // the session we are explicitly clearing now.
                reconnectionManager.stop();

                // Clear persisted session and disconnect
                SessionStore.clear();
                lobbyService.disconnect();
                
                roomListView.setItems(javafx.collections.FXCollections.emptyObservableList());
                statusLabel.setText("Disconnected.");
                statusLabel.setStyle("-fx-text-fill: #e67e22;");
                setConnectedState(false);
            }
        });
    }

    private void handleCreate() {
        String suggestedName = kalume.tictactoe.client.ui.utils.RoomNameGenerator.generate(java.util.UUID.randomUUID().toString());
        
        TextInputDialog dialog = new TextInputDialog(suggestedName);
        dialog.setTitle("New Room Name");
        dialog.setHeaderText("Give your room a name!");
        dialog.setContentText("Room Name:");
        
        // Style the dialog after showing so nodes are available
        dialog.getDialogPane().setStyle("-fx-background-color: #2c3e50;");
        dialog.getDialogPane().lookupAll(".label").forEach(node ->
            node.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 13;")
        );
        // Style the header area
        javafx.scene.Node headerPanel = dialog.getDialogPane().lookup(".header-panel");
        if (headerPanel != null) {
            headerPanel.setStyle("-fx-background-color: #34495e;");
        }
        // Style the text field
        javafx.scene.Node textField = dialog.getDialogPane().lookup(".text-field");
        if (textField != null) {
            textField.setStyle("-fx-background-color: #1a252f; -fx-text-fill: white; -fx-prompt-text-fill: #7f8c8d;");
        }
        
        java.util.Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return; // User cancelled
        
        String finalName = result.get();
        setConnectedState(true); // keep buttons locked while waiting
        createBtn.setDisable(true);
        lobbyService.createRoom(finalName, response -> {
            Platform.runLater(() -> {
                createBtn.setDisable(false);
                if (response.startsWith("OK")) {
                    String roomId = ProtocolParser.extractValue(response, "roomId");
                    gameService.setRoom(roomId);
                    gameService.setCurrentRoomName(finalName);
                    gameService.setUserSymbol(Symbol.X);
                    switchToGame();
                } else {
                    statusLabel.setText(response);
                }
            });
        });
    }

    private void handleJoin() {
        GameRoom selected = roomListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            joinBtn.setDisable(true);
            lobbyService.joinRoom(selected.getId(), response -> {
                Platform.runLater(() -> {
                    joinBtn.setDisable(false);
                    if (response.startsWith("OK")) {
                        gameService.setRoom(selected.getId());
                        gameService.setCurrentRoomName(selected.getFriendlyName());
                        gameService.setUserSymbol(Symbol.O);
                        switchToGame();
                    } else {
                        statusLabel.setText(response);
                    }
                });
            });
        }
    }

    private void switchToGame() {
        GameController gameController = new GameController(gameService, () -> app.showLobby());
        app.setGameController(gameController);
        
        Stage stage = app.getPrimaryStage();
        Scene scene = stage.getScene();
        Parent gameView = gameController.getView();
        
        if (scene == null) {
            stage.setScene(new Scene(gameView, 600, 750));
        } else {
            scene.setRoot(gameView);
        }
        
        stage.setTitle("Tic-Tac-Toe Heaven - In Game");
        stage.sizeToScene();
    }

    public Parent getView() {
        return view;
    }
}
