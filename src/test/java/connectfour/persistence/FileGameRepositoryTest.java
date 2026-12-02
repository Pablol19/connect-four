package connectfour.persistence;

import connectfour.ai.Difficulty;
import connectfour.model.GameMemento;
import connectfour.player.PlayerSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileGameRepositoryTest {
    @TempDir
    Path folder;
    private Path file;
    private GameRepository repository;

    @BeforeEach
    void setUp() {
        file = folder.resolve("saves").resolve("game.properties");
        repository = new FileGameRepository(file);
    }

    @Test
    void thereIsNothingToLoadAtFirst() {
        assertTrue(repository.load().isEmpty());
    }

    @Test
    void loadsWhatWasSaved() {
        repository.save(game(3, 4, 3));

        assertEquals(game(3, 4, 3), repository.load().orElseThrow());
    }

    @Test
    void loadsAGameWithoutMoves() {
        repository.save(game());

        assertEquals(game(), repository.load().orElseThrow());
    }

    @Test
    void savingReplacesThePreviousGame() {
        repository.save(game(1));
        repository.save(game(1, 2));

        assertEquals(game(1, 2), repository.load().orElseThrow());
    }

    @Test
    void deleteRemovesTheGame() {
        repository.save(game(1));
        repository.delete();

        assertTrue(repository.load().isEmpty());
    }

    @Test
    void aDamagedFileIsIgnored() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, "first.name=Ana\nsecond.name=Luis\nmoves=1,x");
        assertTrue(repository.load().isEmpty());

        Files.writeString(file, "nothing useful");
        assertTrue(repository.load().isEmpty());
    }

    private SavedGame game(Integer... columns) {
        return new SavedGame(PlayerSpec.human("Ana Nuñez"), PlayerSpec.computer(Difficulty.MEDIUM),
                new GameMemento(List.of(columns)));
    }
}
