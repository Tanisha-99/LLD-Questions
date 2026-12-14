package entities;

public class Move {
    private Cell source;
    private Cell destination;

    public Move(Cell source, Cell destination) {
        this.source = source;
        this.destination = destination;
    }

    public Cell getSource() {
        return source;
    }

    public Cell getDestination() {
        return destination;
    }
}
