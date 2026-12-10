package cardgame.command;

public interface GameCommand {
    void execute();

    void undo();

    boolean isUndoable();

    String getDescription();
}