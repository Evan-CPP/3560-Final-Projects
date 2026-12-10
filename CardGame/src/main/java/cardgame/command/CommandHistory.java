package cardgame.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class CommandHistory {
    private final Deque<GameCommand> undoStack = new ArrayDeque<>();
    private final List<String> actionLog = new ArrayList<>();

    public void executeCommand(GameCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command must not be null.");
        }
        command.execute();
        actionLog.add(command.getDescription());

        if (command.isUndoable()) {
            undoStack.push(command);
        } else {
            undoStack.clear();
        }
    }

    /**
     * Undoes the most recent undoable command in the current turn.
     *
     * @return the undone command, or empty if nothing can be undone
     */
    public Optional<GameCommand> undoLast() {
        if (undoStack.isEmpty()) {
            return Optional.empty();
        }
        GameCommand last = undoStack.pop();
        last.undo();
        actionLog.add("Undo: " + last.getDescription());
        return Optional.of(last);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public int getUndoDepth() {
        return undoStack.size();
    }

    public void clearUndoStack() {
        undoStack.clear();
    }

    public List<String> getActionLog() {
        return Collections.unmodifiableList(actionLog);
    }

    public void clearAll() {
        undoStack.clear();
        actionLog.clear();
    }
}