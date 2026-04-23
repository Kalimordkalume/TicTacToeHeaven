package kalume.tictactoe.client.application;

import kalume.tictactoe.client.domain.Board;
import kalume.tictactoe.client.infrastructure.network.utils.ProtocolParser;
import kalume.tictactoe.shared.domain.Symbol;

import java.util.function.Consumer;

public class GameService {
    private final ServerGateway serverGateway;
    private final Board board;
    private String currentRoomId;
    private String currentRoomName = "Unnamed Room";
    private Symbol userSymbol = Symbol.NONE;
    
    private String player1Name = "Waiting...";
    private String player2Name = "Waiting...";
    private Symbol currentTurn = Symbol.NONE;
    private boolean gameInProgress = false;

    public GameService(ServerGateway serverGateway) {
        this.serverGateway = serverGateway;
        this.board = new Board();
    }

    public void setRoom(String roomId) {
        this.currentRoomId = roomId;
    }

    public void setCurrentRoomName(String name) {
        this.currentRoomName = name;
    }

    public String getCurrentRoomName() {
        return currentRoomName;
    }

    public String getCurrentRoomId() {
        return currentRoomId;
    }

    public void updateRoomName(String newName, Consumer<String> onResult) {
        serverGateway.updateRoomName(currentRoomId, newName, onResult);
    }

    public void leaveRoom(Consumer<String> onResult) {
        if (currentRoomId != null) {
            String roomId = currentRoomId;
            // Optimistically clear local room ID
            this.currentRoomId = null;
            this.userSymbol = Symbol.NONE;
            this.gameInProgress = false;
            board.clear();
            serverGateway.leaveRoom(roomId, onResult);
        } else {
            onResult.accept("OK");
        }
    }

    public void setUserSymbol(Symbol symbol) {
        this.userSymbol = symbol;
    }

    public Symbol getUserSymbol() {
        return userSymbol;
    }

    public void makeMove(int row, int col, Consumer<String> onResult) {
        serverGateway.move(currentRoomId, row, col, onResult);
    }

    public void proposeRematch(Consumer<String> onResult) {
        serverGateway.rematch(currentRoomId, onResult);
    }

    public Board getBoard() {
        return board;
    }

    public void updateBoard(int row, int col, Symbol symbol) {
        board.setCell(row, col, symbol);
    }

    public String getPlayer1Name() { return player1Name; }
    public String getPlayer2Name() { return player2Name; }
    
    public Symbol getCurrentTurn() { return currentTurn; }
    
    public boolean isMyTurn() {
        return currentTurn != Symbol.NONE && currentTurn == userSymbol;
    }

    public boolean isGameInProgress() {
        return gameInProgress;
    }

    public void handleServerEvent(String event, Consumer<String> onUiUpdate) {
        // EVENT MOVE_MADE roomId:xxx playerId:xxx symbol:X row:0 col:1
        // EVENT GAME_STARTED roomId:xxx player1:Alice player2:Bob
        // EVENT GAME_FINISHED roomId:xxx winner:X
        if (event.contains("MOVE_PLAYED") || event.contains("MOVE_MADE")) {
            try {
                int row = Integer.parseInt(ProtocolParser.extractValue(event, "row"));
                int col = Integer.parseInt(ProtocolParser.extractValue(event, "col"));
                Symbol symbol = Symbol.valueOf(ProtocolParser.extractValue(event, "symbol"));
                updateBoard(row, col, symbol);
                
                // Switch turn to the other player
                this.currentTurn = (symbol == Symbol.X) ? Symbol.O : Symbol.X;
                
                onUiUpdate.accept("MOVE");
            } catch (Exception e) {
                // Ignore parsing errors
            }
        } else if (event.contains("GAME_STARTED")) {
            this.player1Name = ProtocolParser.extractValue(event, "player1");
            this.player2Name = ProtocolParser.extractValue(event, "player2");
            if (this.player1Name.isEmpty()) this.player1Name = "Player 1";
            if (this.player2Name.isEmpty()) this.player2Name = "Waiting...";
            
            // On restart, clear the local board
            this.board.clear();
            this.gameInProgress = true;
            this.currentTurn = Symbol.X; // X starts by default in this domain
            onUiUpdate.accept("STARTED");
        } else if (event.contains("REMATCH_REQUESTED")) {
            onUiUpdate.accept("REMATCH_REQUESTED");
        } else if (event.contains("GAME_FINISHED")) {
            this.gameInProgress = false;
            String winner = ProtocolParser.extractValue(event, "winner");
            if (winner.isEmpty()) {
                winner = ProtocolParser.extractValue(event, "reason");
                if (winner.isEmpty()) winner = "Unknown";
            }
            onUiUpdate.accept("FINISHED:" + winner);
        } else if (event.contains("PLAYER_DISCONNECTED")) {
            onUiUpdate.accept("PLAYER_DISCONNECTED");
        } else if (event.contains("PLAYER_RECONNECTED")) {
            onUiUpdate.accept("PLAYER_RECONNECTED");
        } else if (event.contains("PLAYER_ABANDONED")) {
            this.gameInProgress = false;
            onUiUpdate.accept("OPPONENT_LEFT");
        }
    }
}
