package connectfour.model;

import connectfour.TestPlayer;
import connectfour.rules.FourInARowDetector;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameMementoTest {
    private Game newGame() {
        return new Game(new Board(), new TestPlayer("Red", Disc.RED),
                new TestPlayer("Yellow", Disc.YELLOW), new FourInARowDetector());
    }

    @Test
    void aRestoredGameContinuesWhereItWasLeft() {
        Game original = newGame();
        original.playColumn(3);
        original.playColumn(3);
        original.playColumn(5);

        Game restored = newGame();
        restored.restore(original.createMemento());

        assertEquals(original.getMoveHistory(), restored.getMoveHistory());
        assertEquals(Disc.YELLOW, restored.getCurrentPlayer().getDisc());
        assertEquals(2, restored.getBoard().getHeight(3));
    }

    @Test
    void movesCanBeUndoneAfterRestoring() {
        Game restored = newGame();
        restored.restore(new GameMemento(List.of(2, 4)));

        restored.undoLastMove();

        assertEquals(0, restored.getBoard().getHeight(4));
        assertEquals(Disc.YELLOW, restored.getCurrentPlayer().getDisc());
    }

    @Test
    void listenersAreNotNotifiedWhileRestoring() {
        Game restored = newGame();
        List<Move> seen = new ArrayList<>();
        restored.addListener(new GameListener() {
            @Override
            public void onMovePlayed(Game game, Move move) {
                seen.add(move);
            }
        });

        restored.restore(new GameMemento(List.of(0, 1, 2)));

        assertEquals(List.of(), seen);
    }

    @Test
    void aStartedGameCannotBeRestored() {
        Game game = newGame();
        game.playColumn(0);

        assertThrows(IllegalStateException.class, () -> game.restore(new GameMemento(List.of(1))));
    }

    @Test
    void laterMovesDoNotChangeTheMemento() {
        Game game = newGame();
        game.playColumn(0);
        GameMemento memento = game.createMemento();

        game.playColumn(1);

        assertEquals(List.of(0), memento.columns());
    }
}
