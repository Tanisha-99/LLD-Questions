package strategy.Piece;

import entities.Board;
import entities.Position;

import java.util.List;

public interface PieceMovementStrategy {
    List<Position> getPossibleMoves(Board board, Position currentPosition);

    List<Position> getAttackedCells(
            Board board, Position currentPosition);
}
