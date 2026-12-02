package connectfour.persistence;

import java.util.Optional;

class InMemoryGameRepository implements GameRepository {
    private SavedGame saved;

    @Override
    public void save(SavedGame game) {
        saved = game;
    }

    @Override
    public Optional<SavedGame> load() {
        return Optional.ofNullable(saved);
    }

    @Override
    public void delete() {
        saved = null;
    }
}
