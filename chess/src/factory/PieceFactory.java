package factory;

import entities.Color;
import entities.Piece;
import entities.PieceType;
import strategy.Piece.*;

public class PieceFactory {
    public static Piece createPiece(PieceType pieceType, Color color) {
        PieceMovementStrategy pieceMovementStrategy;

        switch (pieceType) {

            case KING:
                pieceMovementStrategy = new KingMovementStrategy();
                break;

            case QUEEN:
                pieceMovementStrategy = new QueenMovementStrategy();
                break;

            case ROOK:
                pieceMovementStrategy = new RookMovementStrategy();
                break;

            case BISHOP:
                pieceMovementStrategy = new BishopMovementStrategy();
                break;

            case KNIGHT:
                pieceMovementStrategy = new KnightMovementStrategy();
                break;

            case PAWN:
                pieceMovementStrategy = new PawnMovementStrategy();
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported piece type"
                );
        }

        return new Piece(pieceType, color, pieceMovementStrategy);
    }
}
