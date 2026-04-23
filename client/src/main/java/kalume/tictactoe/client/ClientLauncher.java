package kalume.tictactoe.client;

/**
 * Entry point for the shaded Fat JAR.
 * Avoids JavaFX module system issues when launching from a single JAR.
 */
public class ClientLauncher {
    public static void main(String[] args) {
        TicTacToeApplication.main(args);
    }
}
