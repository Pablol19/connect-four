package connectfour.model;

import java.util.List;

// Memento: the columns played so far are enough to rebuild the position.
public record GameMemento(List<Integer> columns) {
    public GameMemento {
        columns = List.copyOf(columns);
    }
}
