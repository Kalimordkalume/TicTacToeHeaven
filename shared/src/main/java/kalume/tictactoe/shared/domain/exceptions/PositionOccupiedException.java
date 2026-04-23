package kalume.tictactoe.shared.domain.exceptions;

public class PositionOccupiedException extends DomainException {
    public PositionOccupiedException(String message) {
        super(message);
    }
}
