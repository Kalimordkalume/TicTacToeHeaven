package kalume.tictactoe.server.infrastructure.network;

import kalume.tictactoe.shared.protocol.CommandRequest;
import kalume.tictactoe.shared.protocol.CommandType;

import java.util.HashMap;
import java.util.Map;

/**
 * Parses space-delimited text commands from the terminal into CommandRequest objects.
 * Example: "AUTH Abraham" -> type: AUTHENTICATE, payload: {name: Abraham}
 */
public class PlainTextCommandParser {
    public static final PlainTextCommandParser INSTANCE = new PlainTextCommandParser();

    public CommandRequest parse(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        String[] tokens = line.trim().split("\\s+");
        String messageId = null;
        int commandIndex = 0;

        // Check if the first token is a Message ID
        if (tokens[0].startsWith("MSG_")) {
            messageId = tokens[0];
            commandIndex = 1;
        }

        if (tokens.length <= commandIndex) {
            return null;
        }

        String commandName = tokens[commandIndex].toUpperCase();

        try {
            CommandType type = mapCommandName(commandName);
            Map<String, String> payload = mapTokensToPayload(type, tokens, commandIndex);
            return new CommandRequest(type, payload, messageId);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private CommandType mapCommandName(String name) {
        return switch (name) {
            case "AUTH", "AUTHENTICATE" -> CommandType.AUTHENTICATE;
            case "CREATE" -> CommandType.CREATE_GAME;
            case "JOIN" -> CommandType.JOIN_GAME;
            case "MOVE" -> CommandType.MOVE;
            case "LIST" -> CommandType.LIST_GAMES;
            case "UPDATE_ROOM_NAME" -> CommandType.UPDATE_ROOM_NAME;
            case "LEAVE" -> CommandType.LEAVE_GAME;
            case "REMATCH" -> CommandType.REMATCH;
            default -> throw new IllegalArgumentException("Unknown command: " + name);
        };
    }

    private Map<String, String> mapTokensToPayload(CommandType type, String[] tokens, int cmdIdx) {
        Map<String, String> payload = new HashMap<>();

        switch (type) {
            case AUTHENTICATE -> {
                if (tokens.length >= cmdIdx + 2) payload.put("name", tokens[cmdIdx + 1]);
                if (tokens.length >= cmdIdx + 3) payload.put("sessionId", tokens[cmdIdx + 2]);
            }
            case JOIN_GAME, LEAVE_GAME, REMATCH -> {
                if (tokens.length >= cmdIdx + 2) payload.put("roomId", tokens[cmdIdx + 1]);
            }
            case UPDATE_ROOM_NAME -> {
                if (tokens.length >= cmdIdx + 2) {
                    // Expecting roomId:VAL newName:VAL (simplified for this parser)
                    for (int i = cmdIdx + 1; i < tokens.length; i++) {
                        String[] pair = tokens[i].split(":", 2);
                        if (pair.length == 2) payload.put(pair[0], pair[1]);
                    }
                }
            }
            case CREATE_GAME -> {
                if (tokens.length >= cmdIdx + 2) {
                    for (int i = cmdIdx + 1; i < tokens.length; i++) {
                        String[] pair = tokens[i].split(":", 2);
                        if (pair.length == 2 && pair[0].equalsIgnoreCase("name")) {
                            payload.put("name", pair[1]);
                        }
                    }
                }
            }
            case MOVE -> {
                if (tokens.length >= cmdIdx + 2) payload.put("roomId", tokens[cmdIdx + 1]);
                if (tokens.length >= cmdIdx + 3) payload.put("row", tokens[cmdIdx + 2]);
                if (tokens.length >= cmdIdx + 4) payload.put("col", tokens[cmdIdx + 3]);
            }
            // LIST and CREATE don't need params or handle them internally
            default -> {}
        }

        return payload;
    }
}
