package kalume.tictactoe.client.domain;

import kalume.tictactoe.shared.domain.Symbol;

public record Player(String id, String name, Symbol symbol) {
    public static Player empty() {
        return new Player("", "Waiting...", Symbol.NONE);
    }
}
