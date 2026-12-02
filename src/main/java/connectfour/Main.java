package connectfour;

import connectfour.model.Board;
import connectfour.model.Disc;
import connectfour.model.Game;
import connectfour.persistence.AutoSaver;
import connectfour.persistence.FileGameRepository;
import connectfour.persistence.GameRepository;
import connectfour.persistence.SavedGame;
import connectfour.player.PlayerFactory;
import connectfour.rules.FourInARowDetector;
import connectfour.rules.WinDetector;
import connectfour.ui.console.ConsoleHumanInput;
import connectfour.ui.console.ConsoleMenu;
import connectfour.ui.console.ConsoleView;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

// Composition root: the concrete classes are chosen and wired here.
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        PrintStream out = System.out;
        ConsoleView view = new ConsoleView(out);
        WinDetector winDetector = new FourInARowDetector();
        GameRepository repository = new FileGameRepository(Path.of("saves", "game.properties"));
        PlayerFactory players = new PlayerFactory(
                new ConsoleHumanInput(in, out, view), winDetector, new Random());

        out.println("=== Connect Four ===");
        Optional<SavedGame> chosen = new ConsoleMenu(in, out).chooseGame(repository.load());
        chosen.ifPresent(setup -> play(setup, players, winDetector, repository, view));
    }

    private static void play(SavedGame setup, PlayerFactory players, WinDetector winDetector,
                             GameRepository repository, ConsoleView view) {
        Game game = new Game(new Board(),
                players.create(setup.first(), Disc.RED),
                players.create(setup.second(), Disc.YELLOW),
                winDetector);
        game.restore(setup.position());
        game.addListener(new AutoSaver(repository, setup.first(), setup.second()));
        game.addListener(view);
        view.showStart(game);
        game.play();
    }
}
