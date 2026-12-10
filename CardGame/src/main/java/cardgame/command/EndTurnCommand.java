package cardgame.command;

import cardgame.core.Player;
import cardgame.event.EventBus;
import cardgame.event.GameEvent;

public class EndTurnCommand implements GameCommand {
    private final Player player;
    private final int turnNumber;
    private final EventBus eventBus;
    private boolean executed;

    public EndTurnCommand(Player player, int turnNumber, EventBus eventBus) {
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        if (turnNumber <= 0) {
            throw new IllegalArgumentException("Turn number must be positive.");
        }
        this.player = player;
        this.turnNumber = turnNumber;
        this.eventBus = eventBus;
    }

    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("EndTurnCommand has already been executed.");
        }
        player.endTurn();
        if (eventBus != null) {
            eventBus.publish(GameEvent.turnEnded(player, turnNumber));
        }
        executed = true;
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("Ending a turn cannot be undone.");
    }

    @Override
    public boolean isUndoable() {
        return false;
    }

    @Override
    public String getDescription() {
        return "End Turn " + turnNumber;
    }
}