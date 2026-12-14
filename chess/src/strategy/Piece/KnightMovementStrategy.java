package strategy.Piece;

public class KnightMovementStrategy
        extends OffsetMovementStrategy {

    public KnightMovementStrategy() {
        super(new int[][] {
                {-2, -1}, {-2, 1},
                {2, -1},  {2, 1},
                {-1, -2}, {-1, 2},
                {1, -2},  {1, 2}
        });
    }
}
