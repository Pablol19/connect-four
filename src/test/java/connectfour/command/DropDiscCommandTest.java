package connectfour.command;

import connectfour.model.Board;
import connectfour.model.Disc;
import connectfour.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DropDiscCommandTest {
    private final Board board = new Board();
    private final DropDiscCommand command = new DropDiscCommand(board, 2, Disc.RED);

    @Test
    void executeDropsTheDiscAndUndoRemovesIt() {
        command.execute();
        assertEquals(new Move(2, 0, Disc.RED), command.getMove());

        command.undo();
        assertTrue(board.isEmpty());
    }

    @Test
    void cannotExecuteTwiceOrUndoBeforeExecuting() {
        assertThrows(IllegalStateException.class, command::undo);
        command.execute();
        assertThrows(IllegalStateException.class, command::execute);
    }

    @Test
    void historyPopsTheLastCommandFirst() {
        CommandHistory<Command> history = new CommandHistory<>();
        DropDiscCommand second = new DropDiscCommand(board, 3, Disc.YELLOW);
        history.push(command);
        history.push(second);

        assertEquals(List.of(command, second), history.inOrder());
        assertEquals(second, history.pop());
        assertEquals(command, history.pop());
        assertThrows(IllegalStateException.class, history::pop);
    }
}
