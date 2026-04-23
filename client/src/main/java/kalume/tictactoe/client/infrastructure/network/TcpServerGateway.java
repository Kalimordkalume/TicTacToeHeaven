package kalume.tictactoe.client.infrastructure.network;

import kalume.tictactoe.client.application.ServerGateway;
import kalume.tictactoe.client.domain.GameRoom;
import kalume.tictactoe.client.infrastructure.network.utils.ProtocolParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;

public class TcpServerGateway implements ServerGateway {
    private static final Logger logger = LoggerFactory.getLogger(TcpServerGateway.class);

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private Consumer<String> eventListener;
    private ExecutorService executor;
    private boolean running = false;

    private final Map<String, Consumer<String>> pendingRequests = new ConcurrentHashMap<>();
    private final AtomicInteger messageIdCounter = new AtomicInteger(1);
    private Consumer<Boolean> connectionListener;

    @Override
    public void connect(String host, int port) throws Exception {
        socket = createSocket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);
        running = true;
        
        if (executor == null || executor.isShutdown()) {
            executor = Executors.newSingleThreadExecutor();
        }
        
        executor.submit(this::readLoop);
        if (connectionListener != null) connectionListener.accept(true);
    }

    protected Socket createSocket(String host, int port) throws IOException {
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
            }, new java.security.SecureRandom());
            
            SSLSocketFactory factory = sc.getSocketFactory();
            SSLSocket sslSocket = (SSLSocket) factory.createSocket(host, port);
            sslSocket.startHandshake();
            return sslSocket;
        } catch (Exception e) {
            throw new IOException("Unable to create secure socket", e);
        }
    }

    public void setConnectionListener(Consumer<Boolean> listener) {
        this.connectionListener = listener;
    }
    
    private void readLoop() {
        try {
            while (running) {
                String line = reader.readLine();
                if (line == null) break;
                processIncomingMessage(line);
            }
        } catch (IOException e) {
            if (running) {
                logger.error("Connection lost: {}", e.getMessage());
            }
        } finally {
            boolean wasRunning = running;
            disconnect();
            if (wasRunning && connectionListener != null) {
                connectionListener.accept(false);
            }
        }
    }

    private synchronized void processIncomingMessage(String line) throws IOException {
        logger.debug("Received: {}", line);
        
        String messageId = ProtocolParser.extractMessageId(line);
        String cleanLine = ProtocolParser.removeMessageId(line);

        if (cleanLine.startsWith("EVENT ")) {
            if (eventListener != null) {
                eventListener.accept(cleanLine);
            }
        } else if (cleanLine.contains("rooms available")) {
            // Handle multi-line LIST response
            try {
                int count = Integer.parseInt(cleanLine.split(" ")[1]);
                StringBuilder sb = new StringBuilder(cleanLine);
                for (int i = 0; i < count; i++) {
                    String roomLine = reader.readLine();
                    if (roomLine != null) {
                        sb.append("\n").append(roomLine);
                    }
                }
                
                if (messageId != null) {
                    Consumer<String> callback = pendingRequests.remove(messageId);
                    if (callback != null) {
                        callback.accept(sb.toString());
                    }
                }
            } catch (Exception e) {
                logger.error("Error parsing LIST response: {}", e.getMessage());
            }
        } else {
            if (messageId != null) {
                Consumer<String> callback = pendingRequests.remove(messageId);
                if (callback != null) {
                    callback.accept(cleanLine);
                }
            } else {
                logger.warn("Received non-event message without ID: {}", cleanLine);
            }
        }
    }

    private void sendCommand(String command, Consumer<String> onResult) {
        if (!isConnected()) {
            onResult.accept("ERROR Not connected");
            return;
        }
        
        String messageId = "MSG_" + messageIdCounter.getAndIncrement();
        pendingRequests.put(messageId, onResult);
        
        String formattedCommand = ProtocolParser.formatCommand(messageId, command);
        writer.println(formattedCommand);
    }

    @Override
    public void authenticate(String name, Integer age, String email, Consumer<String> onResult) {
        authenticate(name, null, age, email, onResult);
    }

    @Override
    public void authenticate(String name, String sessionId, Integer age, String email, Consumer<String> onResult) {
        StringBuilder cmd = new StringBuilder("AUTH ").append(name);
        if (sessionId != null) {
            cmd.append(" sessionId:").append(sessionId);
        }
        if (age != null) {
            cmd.append(" age:").append(age);
        }
        if (email != null) {
            cmd.append(" email:").append(email);
        }
        sendCommand(cmd.toString(), onResult);
    }

    @Override
    public void createRoom(Consumer<String> onResult) {
        createRoom(null, onResult);
    }

    @Override
    public void createRoom(String name, Consumer<String> onResult) {
        String cmd = "CREATE" + (name != null ? " name:" + name : "");
        sendCommand(cmd, onResult);
    }

    @Override
    public void updateRoomName(String roomId, String newName, Consumer<String> onResult) {
        String cmd = "UPDATE_ROOM_NAME roomId:" + roomId + " newName:" + newName;
        sendCommand(cmd, onResult);
    }

    @Override
    public void joinRoom(String roomId, Consumer<String> onResult) {
        sendCommand("JOIN " + roomId, onResult);
    }

    @Override
    public void move(String roomId, int row, int col, Consumer<String> onResult) {
        sendCommand("MOVE " + roomId + " " + row + " " + col, onResult);
    }

    @Override
    public void leaveRoom(String roomId, Consumer<String> onResult) {
        sendCommand("LEAVE " + roomId, onResult);
    }

    @Override
    public void rematch(String roomId, Consumer<String> onResult) {
        sendCommand("REMATCH " + roomId, onResult);
    }

    @Override
    public void listRooms(Consumer<List<GameRoom>> onResult) {
        sendCommand("LIST", response -> {
            List<GameRoom> rooms = new ArrayList<>();
            try {
                String[] lines = response.split("\n");
                // The server response starts with "OK X rooms available:", so we start at index 1
                for (int i = 1; i < lines.length; i++) {
                    String line = lines[i].trim();
                    if (line.isEmpty()) continue;

                    String id = ProtocolParser.extractValue(line, "RoomID");
                    String name = ProtocolParser.extractValue(line, "Name");
                    String status = ProtocolParser.extractValue(line, "Status");

                    if (!id.isEmpty()) {
                        rooms.add(new GameRoom(id, status, name));
                    }
                }
            } catch (Exception e) {
                logger.error("Error parsing room list: {}", e.getMessage());
            }
            onResult.accept(rooms);
        });
    }

    @Override
    public void setEventListener(Consumer<String> onEvent) {
        this.eventListener = onEvent;
    }

    @Override
    public boolean isConnected() {
        return socket != null && !socket.isClosed() && socket.isConnected() && running;
    }

    @Override
    public void disconnect() {
        running = false;
        try {
            if (socket != null) socket.close();
            executor.shutdown();
        } catch (IOException e) {
            logger.error("Error during disconnect: {}", e.getMessage());
        }
    }
}
