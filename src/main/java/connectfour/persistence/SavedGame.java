package connectfour.persistence;

import connectfour.model.GameMemento;
import connectfour.player.PlayerSpec;

public record SavedGame(PlayerSpec first, PlayerSpec second, GameMemento position) {
}
