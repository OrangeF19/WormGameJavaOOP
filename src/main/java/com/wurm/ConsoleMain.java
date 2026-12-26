package com.wurm;

import com.wurm.controller.GameController;
import com.wurm.model.ColorDie;
import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.Track;
import com.wurm.model.TurnResult;
import com.wurm.view.ConsoleView;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point of the console game (run with {@code --console}).
 */
public class ConsoleMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ConsoleView view = new ConsoleView(System.out);
        GameController controller = new GameController(new Track(), new ColorDie());

        view.showWelcome();
        int playerCount = view.askPlayerCount(scanner);
        List<String> names = view.askPlayerNames(scanner, playerCount);

        Game game = controller.createGame(names);
        controller.startGame();
        view.printBoard(game);

        while (!game.isFinished()) {
            view.promptBets(scanner, controller, game);
            Player current = game.getCurrentPlayer();
            view.pressEnterToRoll(scanner, current);
            TurnResult result = controller.playTurn();
            view.printTurnResult(result);
            view.printBoard(game);
        }

        view.printWinner(game);
        view.printGoodbye();
    }
}
