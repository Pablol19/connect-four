package connectfour.ui.console;

import connectfour.model.Game;
import connectfour.player.HumanInput;
import connectfour.player.Player;

import java.io.PrintStream;
import java.util.Map;
import java.util.Scanner;

public class ConsoleHumanInput implements HumanInput {
    // Returns true when the turn is finished.
    @FunctionalInterface
    private interface Action {
        boolean perform(Game game, Player player);
    }

    private final Scanner in;
    private final PrintStream out;
    private final ConsoleView view;
    private final Map<String, Action> actions = Map.of(
            "q", this::quit,
            "h", this::showHistory,
            "u", this::undo);

    public ConsoleHumanInput(Scanner in, PrintStream out, ConsoleView view) {
        this.in = in;
        this.out = out;
        this.view = view;
    }

    @Override
    public void handleTurn(Game game, Player player) {
        int columns = game.getBoard().getColumns();
        boolean finished = false;
        while (!finished) {
            out.print(player + ", choose a column 1-" + columns + " (u = undo, h = history, q = save and quit): ");
            finished = in.hasNextLine()
                    ? handle(in.nextLine().trim().toLowerCase(), game, player)
                    : quit(game, player);
        }
    }

    private boolean handle(String answer, Game game, Player player) {
        Action action = actions.getOrDefault(answer, (g, p) -> play(answer, g));
        return action.perform(game, player);
    }

    private boolean play(String answer, Game game) {
        try {
            game.playColumn(Integer.parseInt(answer) - 1);
            return true;
        } catch (NumberFormatException e) {
            out.println("Please type a column number, u, h or q.");
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage() + ". Try another one.");
        }
        return false;
    }

    private boolean quit(Game game, Player player) {
        game.abandon();
        return true;
    }

    private boolean showHistory(Game game, Player player) {
        view.showHistory(game);
        return false;
    }

    private boolean undo(Game game, Player player) {
        if (game.undoTurnOf(player) > 0) {
            return true;
        }
        out.println("There is nothing to undo.");
        return false;
    }
}
