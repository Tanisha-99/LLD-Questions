package strategy.Piece;

public class BishopMovementStrategy
        extends SlidingMovementStrategy {

    public BishopMovementStrategy() {
        super(new int[][] {
                {-1, -1}, // Top-left
                {-1, 1},  // Top-right
                {1, -1},  // Bottom-left
                {1, 1}    // Bottom-right
        });
    }
}
