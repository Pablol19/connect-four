package connectfour.player;

import connectfour.ai.Difficulty;

import java.util.Objects;
import java.util.Optional;

// Describes a player so that it can be saved. No difficulty means a human.
public record PlayerSpec(String name, Optional<Difficulty> difficulty) {
    public PlayerSpec {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(difficulty, "difficulty");
    }

    public static PlayerSpec human(String name) {
        return new PlayerSpec(name, Optional.empty());
    }

    public static PlayerSpec computer(Difficulty difficulty) {
        return new PlayerSpec("Computer (" + difficulty.getLabel() + ")", Optional.of(difficulty));
    }
}
