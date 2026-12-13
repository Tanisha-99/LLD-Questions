package models;


public class Board {

    private final Symbol[][] grid;

    private final int size;
    private int filledCells;

    public Board(int size) {
        if (size < 1) {
            throw new IllegalArgumentException(
                    "Board size must be positive"
            );
        }

        this.size = size;
        this.grid = new Symbol[size][size];
        this.filledCells = 0;

        for(int row = 0; row < size; row++) {
            for(int column = 0; column < size; column++) {
                grid[row][column] = Symbol.EMPTY;
            }
        }
    }

    public int getSize() {
        return size;
    }

    public Symbol getCell(Position position) {
        validatePosition(position);

        return grid[position.row()][position.column()];
    }

    private void validatePosition(Position position) {
        if (position == null
                || position.row() < 0
                || position.row() >= size
                || position.column() < 0
                || position.column() >= size) {
            throw new IllegalArgumentException("Invalid position");
        }
    }


    public boolean isValidMove(Position position) {
        if (position == null) {
            return false;
        }

        int row = position.row();
        int column = position.column();

        return row >= 0 && row < size && column >= 0 && column < size && grid[row][column] == Symbol.EMPTY;
    }

    public void makeMove(Position position, Symbol symbol) {
        if (symbol == null || symbol == Symbol.EMPTY) {
            throw new IllegalArgumentException(
                    "Invalid player symbol"
            );
        }

        if (!isValidMove(position)) {
            throw new IllegalArgumentException(
                    "Invalid move: " + position
            );
        }

        int row = position.row();
        int column = position.column();

        grid[row][column] = symbol;
        filledCells++;
    }

    public boolean isFull() {
        return filledCells == size * size;
    }

    public void printBoard() {
        for(int row = 0; row < size; row++) {
            for(int column = 0; column < size; column++) {
                System.out.print(grid[row][column] + " ");
            }

            System.out.println();
        }
    }
}
