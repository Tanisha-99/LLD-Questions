package validator;

import entities.*;

import java.util.List;

public class MoveValidator {

    public boolean isLegalMove(
            Board board,
            Move move,
            Color currentPlayer) {

        Position source = move.getSource().getPosition();
        Position destination = move.getDestination().getPosition();

        // 1. Validate positions.
        if (!source.isValid() || !destination.isValid()) {
            return false;
        }

        Piece movingPiece =
                board.getCell(source).getPiece();

        // 2. Source must contain the current player's piece.
        if (movingPiece == null ||
                movingPiece.getColor() != currentPlayer) {
            return false;
        }

        Piece destinationPiece =
                board.getCell(destination).getPiece();

        // 3. Cannot capture own piece.
        if (destinationPiece != null &&
                destinationPiece.getColor() == currentPlayer) {
            return false;
        }

        // 4. Cannot capture opponent's King.
        if (destinationPiece != null &&
                destinationPiece.getPieceType() == PieceType.KING) {
            return false;
        }

        // 5. Check piece movement rules.
        List<Position> possibleMoves =
                movingPiece.getPieceMovementStrategy()
                        .getPossibleMoves(board, source);

        boolean isPossible = containsPosition(
                possibleMoves, destination);

        if (!isPossible) {
            return false;
        }

        // 6. Simulate move on a copied board.
        Board simulatedBoard = board.copy();

        simulatedBoard.movePiece(move);

        // 7. Own King must not be in check afterward.
        return !isKingInCheck(simulatedBoard, currentPlayer);
    }

    public boolean isKingInCheck(Board board, Color color) {

        Position kingPosition = findKing(board, color);

        return isSquareAttacked(
                board,
                kingPosition,
                color.opposite()
        );
    }

    public boolean isSquareAttacked(
            Board board,
            Position target,
            Color attackingColor) {

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Position current = new Position(row, col);

                Piece piece =
                        board.getCell(current).getPiece();

                if (piece == null ||
                        piece.getColor() != attackingColor) {
                    continue;
                }

                List<Position> attackedSquares =
                        piece.getPieceMovementStrategy()
                                .getAttackedCells(board, current);

                if (containsPosition(attackedSquares, target)) {
                    return true;
                }
            }
        }

        return false;
    }

    private Position findKing(Board board, Color color) {

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Position position = new Position(row, col);

                Piece piece =
                        board.getCell(position).getPiece();

                if (piece != null &&
                        piece.getPieceType() == PieceType.KING &&
                        piece.getColor() == color) {

                    return position;
                }
            }
        }

        throw new IllegalStateException(
                "King not found for color: " + color);
    }

    private boolean containsPosition(
            List<Position> positions,
            Position target) {

        for (Position position : positions) {

            if (position.getRow() == target.getRow() &&
                    position.getColumn() == target.getColumn()) {
                return true;
            }
        }

        return false;
    }
}