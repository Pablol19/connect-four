package connectfour.ui.console;

import connectfour.ai.Difficulty;
import connectfour.model.GameMemento;
import connectfour.persistence.SavedGame;
import connectfour.player.PlayerSpec;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Supplier;

// Asks what to play. Each option knows how to set up its own game.
public class ConsoleMenu {
    private record Option(String label, Supplier<Optional<SavedGame>> setUp) {
    }

    private final Scanner in;
    private final PrintStream out;

    public ConsoleMenu(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    // Empty when the input ends before a game has been chosen.
    public Optional<SavedGame> chooseGame(Optional<SavedGame> saved) {
        List<Option> options = new ArrayList<>();
        options.add(new Option("Human vs Human", this::humanVsHuman));
        options.add(new Option("Human vs Computer", this::humanVsComputer));
        saved.ifPresent(game -> options.add(new Option(
                "Resume " + game.first().name() + " vs " + game.second().name(), () -> Optional.of(game))));
        return choose("Choose an option", options, Option::label).flatMap(option -> option.setUp().get());
    }

    private Optional<SavedGame> humanVsHuman() {
        PlayerSpec first = PlayerSpec.human(askName("Player 1"));
        PlayerSpec second = PlayerSpec.human(askName("Player 2"));
        return Optional.of(newGame(first, second));
    }

    private Optional<SavedGame> humanVsComputer() {
        PlayerSpec human = PlayerSpec.human(askName("Player 1"));
        return choose("Choose a difficulty", List.of(Difficulty.values()), Difficulty::getLabel)
                .map(level -> newGame(human, PlayerSpec.computer(level)));
    }

    private SavedGame newGame(PlayerSpec first, PlayerSpec second) {
        return new SavedGame(first, second, new GameMemento(List.of()));
    }

    private <T> Optional<T> choose(String question, List<T> options, Function<T, String> label) {
        for (int i = 0; i < options.size(); i++) {
            out.println((i + 1) + ") " + label.apply(options.get(i)));
        }
        while (true) {
            out.print(question + " [1-" + options.size() + "]: ");
            if (!in.hasNextLine()) {
                return Optional.empty();
            }
            String answer = in.nextLine().trim();
            for (int i = 0; i < options.size(); i++) {
                if (answer.equals(String.valueOf(i + 1))) {
                    return Optional.of(options.get(i));
                }
            }
            out.println("Please choose one of the listed options.");
        }
    }

    private String askName(String fallback) {
        out.print(fallback + " name: ");
        String name = in.hasNextLine() ? in.nextLine().trim() : "";
        return name.isEmpty() ? fallback : name;
    }
}
