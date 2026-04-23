package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandResponse;
import kalume.tictactoe.shared.protocol.GameEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * TCP Implementation of the Connection interface.
 * Encapsulates the socket and terminal-based serialization.
 */
public class TcpConnection implements Connection {
    private final Socket socket;
    private final BufferedReader reader;
    private final PrintWriter writer;

    public TcpConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.writer = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public CommandRequest receive() throws IOException {
        String line = reader.readLine();
        if (line == null) throw new IOException("Client disconnected");
        return PlainTextCommandParser.INSTANCE.parse(line);
    }

    @Override
    public void send(CommandResponse response) {
        writer.println(TerminalResponseFormatter.INSTANCE.format(response));
    }

    @Override
    public void sendEvent(GameEvent event) {
        writer.println(TerminalResponseFormatter.INSTANCE.formatEvent(event));
    }

    @Override
    public boolean isOpen() {
        return !socket.isClosed() && socket.isConnected();
    }

    @Override
    public void close() throws IOException {
        if (!socket.isClosed()) {
            socket.close();
        }
    }

    @Override
    public String getRemoteAddress() {
        return socket.getRemoteSocketAddress().toString();
    }
}
