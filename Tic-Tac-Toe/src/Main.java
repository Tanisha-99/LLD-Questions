import models.Player;
import models.Symbol;

import strategies.HumanPlayerStrategy;
import strategies.PlayerStrategy;
import strategies.StandardWinningStrategy;
import strategies.WinningStrategy;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Player strategies
        PlayerStrategy playerXStrategy =
                new HumanPlayerStrategy("Player X", scanner);

        PlayerStrategy playerOStrategy =
                new HumanPlayerStrategy("Player O", scanner);

        // Alternatively, use an AI player:
        // PlayerStrategy playerOStrategy =
        //         new RandomPlayerStrategy();

        // Players
        Player playerX = new Player(
                "Tanisha",
                Symbol.X,
                playerXStrategy
        );

        Player playerO = new Player(
                "Computer",
                Symbol.O,
                playerOStrategy
        );

        // Winning strategy
        WinningStrategy winningStrategy =
                new StandardWinningStrategy();

        // Create game
        TicTacToeGame game = new TicTacToeGame(
                playerX,
                playerO,
                3,
                winningStrategy
        );

        // Start game
        game.play();
    }
}