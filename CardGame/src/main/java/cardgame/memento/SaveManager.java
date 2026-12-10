package cardgame.memento;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class SaveManager {
    private final Deque<GameMemento> checkpoints = new ArrayDeque<>();

    public void save(GameMemento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("Memento must not be null.");
        }
        checkpoints.push(memento);
    }

    /**
     * Returns the most recently saved checkpoint without removing it,
     * allowing the player to reload the same checkpoint multiple times.
     */
    public GameMemento loadLatest() {
        if (checkpoints.isEmpty()) {
            throw new IllegalStateException("No saved checkpoint available to load.");
        }
        return checkpoints.peek();
    }

    public boolean hasSave() {
        return !checkpoints.isEmpty();
    }

    public int getSaveCount() {
        return checkpoints.size();
    }

    public List<GameMemento> getAllCheckpoints() {
        return Collections.unmodifiableList(new ArrayList<>(checkpoints));
    }

    public void clear() {
        checkpoints.clear();
    }
}