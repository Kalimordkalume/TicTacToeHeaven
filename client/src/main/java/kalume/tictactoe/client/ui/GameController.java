package kalume.tictactoe.client.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import kalume.tictactoe.client.application.GameService;
import kalume.tictactoe.client.ui.components.DibujaCeldas;
import kalume.tictactoe.shared.domain.Symbol;

public class GameController {
    private final GameService gameService;
    private final BorderPane view;
    private final DibujaCeldas[][] cellViews = new DibujaCeldas[3][3];
    
    private final Label playerXLabel = new Label("Waiting...");
    private final Label playerOLabel = new Label("Waiting...");
    private final Label statusLabel = new Label("Initializing room...");
    private final Label mySymbolLabel = new Label("");
    private boolean gameStarted = false;
    private final Label roomNameLabel = new Label("");
    private final Runnable onBackToLobby;
    
    private VBox pXBox;
    private VBox pOBox;
    private final Button rematchBtn = new Button("Rematch ↻");
    private final Button exitBtn = new Button("Exit to Lobby 🚪");

    public GameController(GameService gameService, Runnable onBackToLobby) {
        this.gameService = gameService;
        this.onBackToLobby = onBackToLobby;
        this.view = createView();
        updateInitialInfo();
    }

    private BorderPane createView() {
        BorderPane root = new BorderPane();
        root.setPrefSize(600, 750);
        root.setStyle("-fx-background-color: #1a1a2e;");

        // Top Navigation Bar
        HBox navBar = new HBox(15);
        navBar.setPadding(new Insets(10, 20, 10, 20));
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0;");

        Button backBtn = new Button("← Lobby");
        backBtn.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #ecf0f1; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-weight: bold;");
        backBtn.setOnAction(e -> handleLeaveRoom());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        roomNameLabel.setText(gameService.getCurrentRoomName());
        roomNameLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 18; -fx-font-weight: bold;");
        
        navBar.getChildren().addAll(backBtn, spacer, roomNameLabel);
        
        if (gameService.getUserSymbol() == Symbol.X) {
            Button editBtn = new Button("✎");
            editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-font-size: 16; -fx-cursor: hand;");
            editBtn.setOnAction(e -> handleRename());
            navBar.getChildren().add(editBtn);
        }

        root.setTop(navBar);

        // Center Content
        VBox centerContent = new VBox(20);
        centerContent.setPadding(new Insets(20, 30, 20, 30));
        centerContent.setAlignment(Pos.CENTER);

        // Header: Player Info
        HBox header = new HBox(40);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: #16213e; -fx-background-radius: 15; -fx-border-color: #0f3460; -fx-border-radius: 15;");

        this.pXBox = createPlayerBox("X", Color.valueOf("#e94560"), playerXLabel);
        this.pOBox = createPlayerBox("O", Color.valueOf("#00d2ff"), playerOLabel);
        
        Label vs = new Label("VS");
        vs.setStyle("-fx-text-fill: #4e4e6a; -fx-font-size: 20; -fx-font-weight: bold;");

        header.getChildren().addAll(pXBox, vs, pOBox);

        // My Symbol Indicator
        mySymbolLabel.setStyle("-fx-text-fill: #8181a5; -fx-font-size: 14; -fx-italic: true;");

        // Game Board
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                final int row = r;
                final int col = c;
                DibujaCeldas cell = new DibujaCeldas();
                cell.setPrefSize(120, 120);
                cell.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 10;");
                cell.setOnMouseClicked(e -> handleCellClick(row, col));
                cellViews[r][c] = cell;
                grid.add(cell, c, r);
            }
        }

        // Status Footer
        statusLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 18; -fx-font-weight: bold;");

        rematchBtn.setVisible(false);
        rematchBtn.setPrefHeight(40);
        rematchBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-size: 14;");
        rematchBtn.setOnAction(e -> handleRematch());

        exitBtn.setVisible(false);
        exitBtn.setPrefHeight(40);
        exitBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-size: 14;");
        exitBtn.setOnAction(e -> handleExit());

        HBox actionsBox = new HBox(15, rematchBtn, exitBtn);
        actionsBox.setAlignment(Pos.CENTER);

        centerContent.getChildren().addAll(header, mySymbolLabel, grid, statusLabel, actionsBox);
        root.setCenter(centerContent);
        
        return root;
    }

    private void handleRename() {
        javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog(gameService.getCurrentRoomName());
        dialog.setTitle("Rename Room");
        dialog.setHeaderText("Change the name of your battleground!");
        dialog.setContentText("New Name:");
        dialog.getDialogPane().setStyle("-fx-background-color: #2c3e50;");
        dialog.getDialogPane().lookupAll(".label").forEach(node ->
            node.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 13;")
        );
        javafx.scene.Node headerPanel = dialog.getDialogPane().lookup(".header-panel");
        if (headerPanel != null) headerPanel.setStyle("-fx-background-color: #34495e;");
        javafx.scene.Node textField = dialog.getDialogPane().lookup(".text-field");
        if (textField != null) textField.setStyle("-fx-background-color: #1a252f; -fx-text-fill: white;");

        java.util.Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().isBlank()) {
            String newName = result.get();
            gameService.updateRoomName(newName, response -> {
                Platform.runLater(() -> {
                    if (response.startsWith("OK")) {
                        gameService.setCurrentRoomName(newName);
                        roomNameLabel.setText(newName);
                    } else {
                        statusLabel.setText("Rename error: " + response);
                    }
                });
            });
        }
    }

    private VBox createPlayerBox(String symbol, Color color, Label nameLabel) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        
        Label symLabel = new Label(symbol);
        symLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: " + toWebColor(color) + ";");
        
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16;");
        
        box.getChildren().addAll(symLabel, nameLabel);
        return box;
    }

    private String toWebColor(Color color) {
        return String.format("#%02X%02X%02X", 
            (int)(color.getRed() * 255), 
            (int)(color.getGreen() * 255), 
            (int)(color.getBlue() * 255));
    }

    private void updateInitialInfo() {
        Symbol mySymbol = gameService.getUserSymbol();
        mySymbolLabel.setText("You are playing as: " + mySymbol);
        
        if (gameService.isGameInProgress()) {
            // Catch up if the game already started (avoids race conditions)
            updateUI("STARTED", "");
            refreshBoard();
        } else {
            if (mySymbol == Symbol.X) {
                statusLabel.setText("Waiting for opponent to join...");
            } else {
                statusLabel.setText("Joining game...");
            }
        }
    }

    private void handleLeaveRoom() {
        String message = gameStarted 
            ? "Leaving now will count as a FORFEIT. Your opponent will win. Are you sure?"
            : "Leaving now will DESTROY the room. Are you sure?";

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Leave Room");
        alert.setHeaderText(null);
        
        // Style the alert a bit (optional, basic styling)
        alert.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");
        alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                gameService.leaveRoom(res -> {
                    Platform.runLater(onBackToLobby);
                });
            }
        });
    }

    private void handleCellClick(int row, int col) {
        if (!gameStarted) {
            statusLabel.setText("Wait! The game hasn't started yet.");
            return;
        }
        
        if (!gameService.isMyTurn()) {
            statusLabel.setText("Wait for your turn!");
            statusLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 18; -fx-font-weight: bold;");
            return;
        }

        gameService.makeMove(row, col, response -> {
            if (!response.startsWith("OK")) {
                Platform.runLater(() -> {
                    statusLabel.setText(response);
                    statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 18;");
                });
            }
        });
    }

    private boolean isLocalWinner(String extra) {
        Symbol mySymbol = gameService.getUserSymbol();
        if (extra.equals("X_WON")) return mySymbol == Symbol.X;
        if (extra.equals("O_WON")) return mySymbol == Symbol.O;
        // If it was a forfeit by the other player, we might have won
        return false; 
    }

    private void handleExit() {
        gameService.leaveRoom(res -> {
            Platform.runLater(onBackToLobby);
        });
    }

    private void handleRematch() {
        rematchBtn.setDisable(true);
        rematchBtn.setText("Waiting...");
        gameService.proposeRematch(res -> {
            if (!res.startsWith("OK")) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error: " + res);
                    rematchBtn.setDisable(false);
                    rematchBtn.setText("Play Again ↻");
                });
            }
        });
    }

    public void updateUI(String type, String extra) {
        Platform.runLater(() -> {
            switch (type) {
                case "MOVE" -> {
                    refreshBoard();
                    refreshTurnIndicator();
                }
                case "STARTED" -> {
                    gameStarted = true;
                    String p1 = gameService.getPlayer1Name();
                    String p2 = gameService.getPlayer2Name();
                    playerXLabel.setText(p1 + (gameService.getUserSymbol() == Symbol.X ? " (You)" : ""));
                    playerOLabel.setText(p2 + (gameService.getUserSymbol() == Symbol.O ? " (You)" : ""));
                    rematchBtn.setVisible(false);
                    rematchBtn.setDisable(false);
                    rematchBtn.setText("Rematch ↻");
                    exitBtn.setVisible(false);
                    refreshBoard();
                    refreshTurnIndicator();
                }
                case "FINISHED" -> {
                    String statusText = "GAME OVER! ";
                    boolean isWinner = isLocalWinner(extra);
                    
                    if (extra.equals("DRAW")) {
                        statusText += "IT'S A DRAW!";
                        rematchBtn.setText("Propose Rematch ↻");
                        rematchBtn.setVisible(true);
                    } else if (isWinner) {
                        statusText += "YOU WON! ★";
                        rematchBtn.setVisible(false); // Winner waits for proposal
                    } else {
                        statusText += "YOU LOST! ☠";
                        rematchBtn.setText("Propose Rematch ↻");
                        rematchBtn.setVisible(true);
                    }
                    
                    statusLabel.setText(statusText);
                    statusLabel.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 20;");
                    exitBtn.setVisible(true);
                }
                case "REMATCH_REQUESTED" -> {
                    statusLabel.setText("Rematch Proposed! Accept?");
                    statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 18; -fx-font-weight: bold;");
                    rematchBtn.setText("Accept Rematch ✓");
                    rematchBtn.setVisible(true);
                    rematchBtn.setDisable(false);
                }
                case "PLAYER_DISCONNECTED" -> {
                    statusLabel.setText("Opponent disconnected!");
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                }
                case "PLAYER_RECONNECTED" -> {
                    statusLabel.setText("Opponent back! Play on.");
                    statusLabel.setStyle("-fx-text-fill: #2ecc71;");
                }
                case "OPPONENT_LEFT" -> {
                    statusLabel.setText("Opponent left the room.");
                    statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Game Over");
                    alert.setHeaderText("Opponent Abandoned");
                    alert.setContentText("Your opponent has left the room. You will be returned to the Lobby.");
                    
                    // Style the alert
                    alert.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");
                    alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
                    alert.getDialogPane().lookup(".header-panel").setStyle("-fx-background-color: #16213e;");

                    alert.showAndWait();
                    onBackToLobby.run();
                }
            }
        });
    }

    private void refreshTurnIndicator() {
        Symbol turn = gameService.getCurrentTurn();
        boolean isMyTurn = gameService.isMyTurn();
        
        // Reset styles
        pXBox.setStyle("-fx-background-color: transparent; -fx-padding: 10; -fx-background-radius: 10;");
        pOBox.setStyle("-fx-background-color: transparent; -fx-padding: 10; -fx-background-radius: 10;");
        
        if (turn == Symbol.X) {
            pXBox.setStyle("-fx-background-color: #1a252f; -fx-padding: 10; -fx-background-radius: 10; -fx-border-color: #e94560; -fx-border-radius: 10; -fx-border-width: 2;");
        } else if (turn == Symbol.O) {
            pOBox.setStyle("-fx-background-color: #1a252f; -fx-padding: 10; -fx-background-radius: 10; -fx-border-color: #00d2ff; -fx-border-radius: 10; -fx-border-width: 2;");
        }
        
        if (isMyTurn) {
            statusLabel.setText("YOUR TURN!");
            statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 22; -fx-font-weight: bold;");
        } else {
            statusLabel.setText("Waiting for opponent...");
            statusLabel.setStyle("-fx-text-fill: #8181a5; -fx-font-size: 18; -fx-font-weight: normal;");
        }
    }

    private void refreshBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Symbol symbol = gameService.getBoard().getCell(r, c);
                cellViews[r][c].setToken(getCharFromSymbol(symbol));
            }
        }
    }

    private char getCharFromSymbol(Symbol s) {
        if (s == Symbol.X) return 'X';
        if (s == Symbol.O) return 'O';
        return ' ';
    }

    public Parent getView() {
        return view;
    }
}
