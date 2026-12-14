package strategy.Piece;

import entities.Board;
import entities.Cell;
import entities.Piece;
import entities.Position;

import java.util.ArrayList;
import java.util.List;

public abstract class SlidingMovementStrategy
        implements PieceMovementStrategy {

    protected final int[][] directions;

    protected SlidingMovementStrategy(int[][] directions) {
        this.directions = directions;
    }

    protected List<Position> getMoves(
            Board board,
            Position currentPosition,
            boolean attacking) {

        List<Position> moves = new ArrayList<>();

        Piece currentPiece =
                board.getCell(currentPosition).getPiece();

        for (int[] direction : directions) {

            int row = currentPosition.getRow() + direction[0];
            int col = currentPosition.getColumn() + direction[1];

            while (true) {

                Position position = new Position(row, col);

                if (!position.isValid()) {
                    break;
                }

                Piece destination =
                        board.getCell(position).getPiece();

                if (destination == null) {
                    moves.add(position);
                } else {

                    if (attacking ||
                            destination.getColor() != currentPiece.getColor()) {

                        moves.add(position);
                    }

                    // Stop after encountering any piece.
                    break;
                }

                row += direction[0];
                col += direction[1];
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