import entities.*;
import validator.MoveValidator;

public class ChessGame {

    private final Board board;
    private final Player whitePlayer;
    private final Player blackPlayer;

    private Player currentPlayer;

    private final MoveValidator moveValidator;

    private GameStatus status;

    public ChessGame(Player whitePlayer, Player blackPlayer) {

        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;

        this.board = new Board(true);
        this.moveValidator = new MoveValidator();

        this.currentPlayer = whitePlayer;
        this.status = GameStatus.IN_PROGRESS;
    }

    public boolean makeMove(Move move) {

        // 1. Game must be active.
        if (status != GameStatus.IN_PROGRESS &&
                status != GameStatus.CHECK) {

            System.out.println("Game is already over.");
            return false;
        }

        // 2. Validate the requested move.
        boolean valid = moveValidator.isLegalMove(
                board,
                move,
                currentPlayer.getColor()
        );

        if (!valid) {
            System.out.println("Invalid move. Try again.");
            return false;
        }

        // 3. Execute the move.
        board.movePiece(move);

        // 4. Switch player.
        switchTurn();

        // 5. Check whether the next player's King is in check.
        if (moveValidator.isKingInCheck(
                board, currentPlayer.getColor())) {

            status = GameStatus.CHECK;

            System.out.println(
                    currentPlayer.getPlayerName() + " is in CHECK!"
            );

        } else {
            status = GameStatus.IN_PROGRESS;
        }

        return true;
    }

    private void switchTurn() {

        currentPlayer =
                currentPlayer.getColor() == Color.WHITE
                        ? blackPlayer
                        : whitePlayer;
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public GameStatus getStatus() {
        return status;
    }
}
