package strategies;

import models.Board;
import models.Position;
import models.Symbol;

import java.util.Optional;

public interface WinningStrategy {

    Optional<Symbol> checkWinner(
            Board board,
            Position lastMove
    );
}
