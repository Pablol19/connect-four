package connectfour.persistence;

import connectfour.TestPlayer;
import connectfour.ai.Difficulty;
import connectfour.model.Board;
import connectfour.model.Disc;
import connectfour.model.Game;
import connectfour.player.PlayerSpec;
import connectfour.rules.FourInARowDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutoSaverTest {
    private final GameRepository repository = new InMemoryGameRepository();
    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(new Board(), new TestPlayer("Ana", Disc.RED),
                new TestPlayer("Computer", Disc.YELLOW), new FourInARowDetector());
        game.addListener(new AutoSaver(repository, PlayerSpec.human("Ana"), PlayerSpec.computer(Difficulty.HARD)));
    }

    @Test
    void savesAfterEveryMove() {
        game.playColumn(3);
        game.playColumn(4);

        assertEquals(List.of(3, 4), savedColumns());
    }

    @Test
    void savesAfterAnUndo() {
        game.playColumn(3);
        game.playColumn(4);
        game.undoLastMove();

        assertEquals(List.of(3), savedColumns());
    }

    @Test
    void keepsTheGameWhenItIsAbandoned() {
        game.playColumn(3);
        game.abandon();

        assertEquals(List.of(3), savedColumns());
    }

    @Test
    void deletesTheGameWhenSomeoneWins() {
        for (int column : new int[]{0, 0, 1, 1, 2, 2, 3}) {
            game.playColumn(column);
        }

        assertTrue(repository.load().isEmpty());
    }

    private List<Integer> savedColumns() {
        return repository.load().orElseThrow().position().columns();
    }
}
