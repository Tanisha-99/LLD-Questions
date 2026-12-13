import models.*;
import states.GameContext;
import states.GameState;
import states.OWonState;
import states.XWonState;
import strategies.PlayerStrategy;
import strategies.WinningStrategy;

import java.util.Objects;
import java.util.Optional;

public class TicTacToeGame implements BoardGames {

    private final Board board;
    private final Player playerX;
    private final Player playerO;
    private final WinningStrategy winningStrategy;

    private Player currentPlayer;
    private GameStatus gameStatus;

    public TicTacToeGame(Player playerX, Player playerO, int boardSize, WinningStrategy winningStrategy) {
        this.playerX = Objects.requireNonNull(playerX);
        this.playerO = Objects.requireNonNull(playerO);
        this.winningStrategy =
                Objects.requireNonNull(winningStrategy);

        this.board = new Board(boardSize);
        this.currentPlayer = playerX;
        this.gameStatus = GameStatus.IN_PROGRESS;
    }

    @Override
    public void play() {
        while (gameStatus == GameStatus.IN_PROGRESS) {
            board.printBoard();

            playTurn();
        }

        board.printBoard();

        announceResult();
    }

    public void playTurn() {
        if (gameStatus != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Game is already over"
            );
        }

        Position move = currentPlayer.makeMove(board);

        if (!board.isValidMove(move)) {
            throw new IllegalArgumentException(
                    "Player returned an invalid move"
            );
        }

        board.makeMove(move, currentPlayer.getSymbol());

        Optional<Symbol> winner =
                winningStrategy.checkWinner(board, move);

        if (winner.isPresent()) {

            gameStatus = winner.get() == Symbol.X
                    ? GameStatus.X_WON
                    : GameStatus.O_WON;

            return;
        }

        if (board.isFull()) {
            gameStatus = GameStatus.DRAW;
            return;
        }

        switchPlayer();
    }

    public void switchPlayer() {
        currentPlayer = (currentPlayer == playerX) ? playerO : playerX;
    }

    public void announceResult() {

        switch (gameStatus) {

            case X_WON -> System.out.println(
                    playerX.getName() + " wins!"
            );

            case O_WON -> System.out.println(
                    playerO.getName() + " wins!"
            );

            case DRAW -> System.out.println("It's a draw!");

            default -> System.out.println("Game is in progress");
        }
    }

    public Board getBoard() {
        return board;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }
}
