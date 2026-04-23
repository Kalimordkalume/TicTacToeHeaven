package kalume.tictactoe.shared.domain;

/**
 * Representation of the Tic-Tac-Toe marks.
 */
public enum Symbol {
    X, 
    O, 
    NONE;

    @Override
    public String toString() {
        return this == NONE ? " " : name();
    }
}
