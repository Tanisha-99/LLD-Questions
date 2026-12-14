package strategy.Piece;

import entities.Board;
import entities.Piece;
import entities.Position;

import java.util.ArrayList;
import java.util.List;

public class KingMovementStrategy
        extends OffsetMovementStrategy {

    public KingMovementStrategy() {
        super(new int[][] {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1},            {0, 1},
                {1, -1},  {1, 0},  {1, 1}
        });
    }
}