package models;

import strategies.PlayerStrategy;

public class Player {
    private String name;
    private Symbol symbol;
    private PlayerStrategy playerStrategy;

    public Player(String name, Symbol symbol, PlayerStrategy playerStrategy) {
        this.name = name;
        this.symbol = symbol;
        this.playerStrategy = playerStrategy;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public Position makeMove(Board board) {
        return playerStrategy.makeMove(board);
    }
}
