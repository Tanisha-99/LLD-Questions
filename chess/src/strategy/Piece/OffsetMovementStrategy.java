package strategy.Piece;

import entities.Board;
import entities.Piece;
import entities.Position;

import java.util.ArrayList;
import java.util.List;

public abstract class OffsetMovementStrategy
        implements PieceMovementStrategy {

    protected final int[][] offsets;

    protected OffsetMovementStrategy(int[][] offsets) {
        this.offsets = offsets;
    }

    protected List<Position> getMoves(
            Board board,
            Position currentPosition,
            boolean attacking) {

        List<Position> moves = new ArrayList<>();

        Piece currentPiece =
                board.getCell(currentPosition).getPiece();

        int row = currentPosition.getRow();
        int col = currentPosition.getColumn();

        for (int[] offset : offsets) {

            Position position = new Position(
                    row + offset[0],
                    col + offset[1]
            );

            if (!position.isValid()) {
                continue;
            }

            Piece destination =
                    board.getCell(position).getPiece();

            if (destination == null ||
                    attacking ||
                    destination.getColor() != currentPiece.getColor()) {

                moves.add(position);
            }
        }

        return moves;
    }

    @Override
    public List<Position> getPossibleMoves(
            Board board, Position currentPosition) {

        return getMoves(board, currentPosition, false);
    }

    @Override
    public List<Position> getAttackedCells(
            Board board, Position currentPosition) {

        return getMoves(board, currentPosition, true);
    }
}
