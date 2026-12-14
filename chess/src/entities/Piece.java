package entities;

import strategy.Piece.PieceMovementStrategy;

public class Piece {
    private final PieceType pieceType;
    private final Color color;
    private final boolean isKilled;
    private final PieceMovementStrategy pieceMovementStrategy;
    private boolean hasMoved;

    public Piece(PieceType pieceType, Color color, PieceMovementStrategy pieceMovementStrategy) {
        this.pieceType = pieceType;
        this.color = color;
        this.isKilled = false;
        this.pieceMovementStrategy = pieceMovementStrategy;
        this.hasMoved = false;
    }

    public boolean isKilled() {
        return isKilled;
    }

    public boolean isWhite() {
        return this.color == Color.WHITE;
    }

    public PieceType getPieceType() {
        return pieceType;
    }

    public Color getColor() {
        return color;
    }

    public String getSymbol() {
        return color.formatSymbol(pieceType.getSymbol());
    }

    public boolean getHasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public PieceMovementStrategy getPieceMovementStrategy() {
        return pieceMovementStrategy;
    }

    public Piece copy() {
        Piece copiedPiece = new Piece(
                pieceType,
                color,
                pieceMovementStrategy
        );

        copiedPiece.setHasMoved(hasMoved);

        return copiedPiece;
    }

}
