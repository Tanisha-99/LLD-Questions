package strategy.Piece;

public class QueenMovementStrategy
        extends SlidingMovementStrategy {

    public QueenMovementStrategy() {
        super(new int[][] {
                {-1, 0},  // Up
                {1, 0},   // Down
                {0, -1},  // Left
                {0, 1},   // Right

                {-1, -1}, // Top-left
                {-1, 1},  // Top-right
                {1, -1},  // Bottom-left
                {1, 1}    // Bottom-right
        });
    }
}
