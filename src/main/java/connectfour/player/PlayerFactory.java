package connectfour.player;

import connectfour.model.Disc;
import connectfour.rules.WinDetector;

import java.util.Objects;
import java.util.Random;

public class PlayerFactory {
    private final HumanInput humanInput;
    private final WinDetector winDetector;
    private final Random random;

    public PlayerFactory(HumanInput humanInput, WinDetector winDetector, Random random) {
        this.humanInput = Objects.requireNonNull(humanInput, "humanInput");
        this.winDetector = Objects.requireNonNull(winDetector, "winDetector");
        this.random = Objects.requireNonNull(random, "random");
    }

    public Player create(PlayerSpec spec, Disc disc) {
        return spec.difficulty()
                .<Player>map(level -> new ComputerPlayer(spec.name(), disc, level.createStrategy(winDetector, random)))
                .orElseGet(() -> new HumanPlayer(spec.name(), disc, humanInput));
    }
}
