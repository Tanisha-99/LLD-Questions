package strategy.Piece;

public class RookMovementStrategy extends SlidingMovementStrategy{

    public RookMovementStrategy() {
        super(new int[][] {
                {-1, 0},  // Up
                {1, 0},   // Down
                {0, -1},  // Left
                {0, 1}    // Right
        });
    }
}
