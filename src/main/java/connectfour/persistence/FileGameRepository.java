package connectfour.persistence;

import connectfour.ai.Difficulty;
import connectfour.model.GameMemento;
import connectfour.player.PlayerSpec;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

// Keeps one game in a properties file.
public class FileGameRepository implements GameRepository {
    private final Path file;

    public FileGameRepository(Path file) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath();
    }

    @Override
    public void save(SavedGame game) {
        Properties data = new Properties();
        writePlayer(data, "first", game.first());
        writePlayer(data, "second", game.second());
        data.setProperty("moves", game.position().columns().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")));
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                data.store(writer, null);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Optional<SavedGame> load() {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            Properties data = new Properties();
            data.load(reader);
            return Optional.of(new SavedGame(
                    readPlayer(data, "first"),
                    readPlayer(data, "second"),
                    new GameMemento(readMoves(data))));
        } catch (IOException | IllegalArgumentException e) {
            return Optional.empty(); // a damaged save counts as no save
        }
    }

    @Override
    public void delete() {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void writePlayer(Properties data, String key, PlayerSpec player) {
        data.setProperty(key + ".name", player.name());
        player.difficulty().ifPresent(level -> data.setProperty(key + ".difficulty", level.name()));
    }

    private PlayerSpec readPlayer(Properties data, String key) {
        String level = data.getProperty(key + ".difficulty");
        return new PlayerSpec(required(data, key + ".name"), Optional.ofNullable(level).map(Difficulty::valueOf));
    }

    private List<Integer> readMoves(Properties data) {
        return Arrays.stream(required(data, "moves").split(","))
                .filter(text -> !text.isBlank())
                .map(Integer::valueOf)
                .toList();
    }

    private String required(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing " + key);
        }
        return value;
    }
}
