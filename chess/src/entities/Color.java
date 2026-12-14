package entities;

public enum Color {
    WHITE,
    BLACK;

    public String formatSymbol(String symbol) {
        return this == WHITE
                ? symbol
                : symbol.toLowerCase();
    }

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
