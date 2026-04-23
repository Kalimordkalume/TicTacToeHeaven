package kalume.tictactoe.shared.protocol;

/**
 * Defines the types of commands supported by the Tic-Tac-Toe protocol.
 */
public enum CommandType {
    AUTHENTICATE,
    CREATE_GAME,
    JOIN_GAME,
    MOVE,
    LIST_GAMES,
    DISCONNECT,
    UPDATE_ROOM_NAME,
    LEAVE_GAME,
    REMATCH
}
