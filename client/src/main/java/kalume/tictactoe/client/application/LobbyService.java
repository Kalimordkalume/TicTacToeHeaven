package kalume.tictactoe.client.application;

import kalume.tictactoe.client.domain.GameRoom;
import java.util.List;
import java.util.function.Consumer;

public class LobbyService {
    private final ServerGateway serverGateway;

    public LobbyService(ServerGateway serverGateway) {
        this.serverGateway = serverGateway;
    }

    public void connect(String host, int port) throws Exception {
        serverGateway.connect(host, port);
    }

    public void setConnectionListener(Consumer<Boolean> listener) {
        serverGateway.setConnectionListener(listener);
    }

    public boolean isConnected() {
        return serverGateway.isConnected();
    }

    public void authenticate(String name, Integer age, String email, Consumer<String> onResult) {
        serverGateway.authenticate(name, age, email, onResult);
    }

    public void authenticate(String name, String sessionId, Integer age, String email, Consumer<String> onResult) {
        serverGateway.authenticate(name, sessionId, age, email, onResult);
    }

    public void listRooms(Consumer<List<GameRoom>> onResult) {
        serverGateway.listRooms(onResult);
    }

    public void createRoom(Consumer<String> onResult) {
        serverGateway.createRoom(onResult);
    }

    public void createRoom(String name, Consumer<String> onResult) {
        serverGateway.createRoom(name, onResult);
    }

    public void joinRoom(String roomId, Consumer<String> onResult) {
        serverGateway.joinRoom(roomId, onResult);
    }

    public void disconnect() {
        serverGateway.disconnect();
    }
}
