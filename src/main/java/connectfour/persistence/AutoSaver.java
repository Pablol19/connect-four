package connectfour.persistence;

import connectfour.model.Game;
import connectfour.model.GameListener;
import connectfour.model.Move;
import connectfour.player.PlayerSpec;

import java.util.Objects;

// Observer that saves after every change and forgets the game once it is finished.
public class AutoSaver implements GameListener {
    private final GameRepository repository;
    private final PlayerSpec first;
    private final PlayerSpec second;

    public AutoSaver(GameRepository repository, PlayerSpec first, PlayerSpec second) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.first = Objects.requireNonNull(first, "first");
        this.second = Objects.requireNonNull(second, "second");
    }

    @Override
    public void onMovePlayed(Game game, Move move) {
        save(game);
    }

    @Override
    public void onMoveUndone(Game game, Move move) {
        save(game);
    }

    @Override
    public void onGameOver(Game game) {
        if (!game.getStatus().canBeResumed()) {
            repository.delete();
        }
    }

    private void save(Game game) {
        repository.save(new SavedGame(first, second, game.createMemento()));
    }
}
