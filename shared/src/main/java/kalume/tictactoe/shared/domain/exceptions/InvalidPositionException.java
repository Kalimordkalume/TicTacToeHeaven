package kalume.tictactoe.shared.domain.exceptions;

public class InvalidPositionException extends DomainException {
    public InvalidPositionException(String message) {
        super(message);
    }
}
