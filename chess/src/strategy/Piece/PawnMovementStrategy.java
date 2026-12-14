package strategy.Piece;

import entities.Board;
import entities.Color;
import entities.Piece;
import entities.Position;

import java.util.ArrayList;
import java.util.List;

public class PawnMovementStrategy
        implements PieceMovementStrategy {

    @Override
    public List<Position> getPossibleMoves(
            Board board, Position currentPosition) {

        List<Position> moves = new ArrayList<>();

        Piece pawn = board.getCell(currentPosition).getPiece();

        int direction = pawn.getColor() == Color.WHITE ? -1 : 1;

        int row = currentPosition.getRow();
        int col = currentPosition.getColumn();

        // One square forward.
        int nextRow = row + direction;

        Position oneStep = new Position(nextRow, col);

        if (!oneStep.isValid() ||
                !board.getCell(oneStep).isEmpty()) {
            return moves;
        }

        moves.add(oneStep);

        // Two squares forward, only from starting position.
        int startingRow =
                pawn.getColor() == Color.WHITE ? 6 : 1;

        if (!pawn.getHasMoved() && row == startingRow) {

            Position twoSteps =
                    new Position(row + 2 * direction, col);

            if (twoSteps.isValid() &&
                    board.getCell(twoSteps).isEmpty()) {

                moves.add(twoSteps);
            }
        }

        // Diagonal captures.
        int[] captureColumns = {col - 1, col + 1};

        for (int captureCol : captureColumns) {

            Position capturePosition =
                    new Position(row + direction, captureCol);

            if (!capturePosition.isValid()) {
                continue;
            }

            Piece destination =
                    board.getCell(capturePosition).getPiece();

            if (destination != null &&
                    destination.getColor() != pawn.getColor()) {

                moves.add(capturePosition);
            }
        }

        return moves;
    }

    @Override
    public List<Position> getAttackedCells(
            Board board, Position currentPosition) {

        List<Position> attackedSquares = new ArrayList<>();

        Piece pawn = board.getCell(currentPosition).getPiece();

        int direction = pawn.getColor() == Color.WHITE ? -1 : 1;

        int row = currentPosition.getRow();
        int col = currentPosition.getColumn();

        int[] captureColumns = {col - 1, col + 1};

        for (int captureCol : captureColumns) {

            Position position =
                    new Position(row + direction, captureCol);

            if (position.isValid()) {
                attackedSquares.add(position);
            }
        }

        return attackedSquares;
    }
}
