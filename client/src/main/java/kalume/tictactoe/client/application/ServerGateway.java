package kalume.tictactoe.client.application;

import kalume.tictactoe.client.domain.GameRoom;
import java.util.List;
import java.util.function.Consumer;

public interface ServerGateway {
    void connect(String host, int port) throws Exception;
    boolean isConnected();
    void setConnectionListener(Consumer<Boolean> listener);
    
    void authenticate(String name, Integer age, String email, Consumer<String> onResult);
    void authenticate(String name, String sessionId, Integer age, String email, Consumer<String> onResult);
    
    void createRoom(Consumer<String> onResult);
    void createRoom(String name, Consumer<String> onResult);
    void updateRoomName(String roomId, String newName, Consumer<String> onResult);
    void joinRoom(String roomId, Consumer<String> onResult);
    void move(String roomId, int row, int col, Consumer<String> onResult);
    void listRooms(Consumer<List<GameRoom>> onResult);
    void leaveRoom(String roomId, Consumer<String> onResult);
    
    void rematch(String roomId, Consumer<String> onResult);
    void setEventListener(Consumer<String> onEvent);
    void disconnect();
}
