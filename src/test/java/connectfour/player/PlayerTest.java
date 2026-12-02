package connectfour.player;

import connectfour.ai.Difficulty;
import connectfour.model.Board;
import connectfour.model.Disc;
import connectfour.model.Game;
import connectfour.rules.FourInARowDetector;
import connectfour.rules.WinDetector;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PlayerTest {
    private final WinDetector detector = new FourInARowDetector();
    private final HumanInput playsColumn6 = (game, player) -> game.playColumn(6);
    private final PlayerFactory factory = new PlayerFactory(playsColumn6, detector, new Random(1));

    @Test
    void computerPlaysTheColumnChosenByItsStrategy() {
        Player computer = new ComputerPlayer("Computer", Disc.RED, (board, me) -> 5);
        Game game = new Game(new Board(), computer, new HumanPlayer("Ana", Disc.YELLOW, playsColumn6), detector);

        computer.takeTurn(game);

        assertEquals(Disc.RED, game.getBoard().getDisc(0, 5));
    }

    @Test
    void humanPlaysWhatTheInjectedInputSays() {
        Player human = new HumanPlayer("Ana", Disc.RED, playsColumn6);
        Game game = new Game(new Board(), human, new HumanPlayer("Luis", Disc.YELLOW, playsColumn6), detector);

        human.takeTurn(game);

        assertEquals(Disc.RED, game.getBoard().getDisc(0, 6));
    }

    @Test
    void factoryCreatesHumansAndComputers() {
        assertInstanceOf(HumanPlayer.class, factory.create(PlayerSpec.human("Ana"), Disc.RED));
        assertInstanceOf(ComputerPlayer.class, factory.create(PlayerSpec.computer(Difficulty.EASY), Disc.YELLOW));
    }

    @Test
    void createdPlayersKeepTheirNameAndDisc() {
        Player player = factory.create(PlayerSpec.human("Ana"), Disc.RED);

        assertEquals("Ana", player.getName());
        assertEquals(Disc.RED, player.getDisc());
        assertEquals("Ana (X)", player.toString());
    }
}
