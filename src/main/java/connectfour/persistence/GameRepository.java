package connectfour.persistence;

import java.util.Optional;

public interface GameRepository {
    void save(SavedGame game);

    Optional<SavedGame> load();

    void delete();
}
