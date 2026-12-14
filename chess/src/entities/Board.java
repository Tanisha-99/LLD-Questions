package entities;

import factory.PieceFactory;

public class Board {
    private final Cell[][] grid;

    public Board(boolean setupPieces) {
        this.grid = new Cell[8][8];
        initialiseCells();

        if(setupPieces)
            initializePieces();
    }

    private void initialiseCells() {

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                grid[row][col] =
                        new Cell(new Position(row, col));
            }
        }
    }

    private void initializePieces() {

        PieceType[] backRow = {
                PieceType.ROOK,
                PieceType.KNIGHT,
                PieceType.BISHOP,
                PieceType.QUEEN,
                PieceType.KING,
                PieceType.BISHOP,
                PieceType.KNIGHT,
                PieceType.ROOK
        };

        // Black pieces
        for (int col = 0; col < 8; col++) {
            grid[0][col].setPiece(
                    PieceFactory.createPiece(backRow[col], Color.BLACK)
            );

            grid[1][col].setPiece(
                    PieceFactory.createPiece(PieceType.PAWN, Color.BLACK)
            );
        }

        // White pieces
        for (int col = 0; col < 8; col++) {
            grid[7][col].setPiece(
                    PieceFactory.createPiece(backRow[col], Color.WHITE)
            );

            grid[6][col].setPiece(
                    PieceFactory.createPiece(PieceType.PAWN, Color.WHITE)
            );
        }
    }

    public Cell getCell(Position position) {
        if(position == null || !position.isValid()) {
            throw new IllegalArgumentException("Invalid position");
        }

        return grid[position.getRow()][position.getColumn()];
    }

    public void movePiece(Move move) {
        Cell source = move.getSource();
        Cell destination = move.getDestination();

        if(source.isEmpty()) {
            throw new IllegalArgumentException(
                    "No piece at source position"
            );
        }

        if(!destination.isEmpty() && destination.getPiece().getColor() == source.getPiece().getColor()) {
            throw new IllegalArgumentException(
                    "destination position is occupied"
            );
        }

        Piece piece = source.getPiece();

        destination.setPiece(piece);
        source.setPiece(null);
        piece.setHasMoved(true);
    }

    public void printBoard() {

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece = grid[row][col].getPiece();

                if (piece == null) {
                    System.out.print(". ");
                } else {
                    System.out.print(piece.getSymbol() + " ");
                }
            }

            System.out.println();
        }
    }

    public Board copy() {
        Board copiedBoard = new Board(false);

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                Position position = new Position(row, col);

                Piece piece = getCell(position).getPiece();

                if (piece != null) {
                    copiedBoard.getCell(position)
                            .setPiece(piece.copy());
                }
            }
        }

        return copiedBoard;
    }
}
