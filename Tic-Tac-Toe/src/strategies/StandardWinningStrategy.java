package strategies;

import models.Board;
import models.Position;
import models.Symbol;

import java.util.Optional;

public class StandardWinningStrategy
        implements WinningStrategy {

    @Override
    public Optional<Symbol> checkWinner(
            Board board,
            Position lastMove) {

        Symbol symbol = board.getCell(lastMove);

        int row = lastMove.row();
        int col = lastMove.column();
        int size = board.getSize();

        // Check row
        if (count(board, row, col, 0, 1, symbol)
                == size) {
            return Optional.of(symbol);
        }

        // Check column
        if (count(board, row, col, 1, 0, symbol)
                == size) {
            return Optional.of(symbol);
        }

        // Check main diagonal
        if (row == col &&
                count(board, row, col, 1, 1, symbol)
                        == size) {
            return Optional.of(symbol);
        }

        // Check anti-diagonal
        if (row + col == size - 1 &&
                count(board, row, col, 1, -1, symbol)
                        == size) {
            return Optional.of(symbol);
        }

        return Optional.empty();
    }

    private int count(
            Board board,
            int row,
            int col,
            int rowDirection,
            int colDirection,
            Symbol symbol) {

        int count = 1;

        // Forward direction
        count += countDirection(
                board, row, col,
                rowDirection, colDirection, symbol
        );

        // Backward direction
        count += countDirection(
                board, row, col,
                -rowDirection, -colDirection, symbol
        );

        return count;
    }

    private int countDirection(
            Board board,
            int row,
            int col,
            int rowDirection,
            int colDirection,
            Symbol symbol) {

        int count = 0;
        int size = board.getSize();

        row += rowDirection;
        col += colDirection;

        while (row >= 0 && row < size
                && col >= 0 && col < size
                && board.getCell(
                new Position(row, col)
        ) == symbol) {

            count++;
            row += rowDirection;
            col += colDirection;
        }

        return count;
    }
}