package cardgame.state;

import cardgame.command.EndTurnCommand;
import cardgame.command.PlayCardCommand;
import cardgame.core.GameEngine;
import cardgame.io.ParsedCommand;

public class PlayerTurnState implements GameState {
    public static final String STATE_NAME = "PLAYER_TURN";

    @Override
    public String getStateName() {
        return STATE_NAME;
    }

    @Override
    public boolean requiresInput() {
        return true;
    }

    @Override
    public void render(GameEngine engine) {
        engine.getRenderer().renderPlayerTurn(
                engine.getEncounterIndex(),
                engine.getTotalEncounters(),
                engine.getTurnNumber(),
                engine.getPlayer(),
                engine.getCurrentEnemy(),
                engine.getCommandHistory().getUndoDepth()
        );
    }

    @Override
    public void handleCommand(GameEngine engine, ParsedCommand command) {
        switch (command.type()) {
            case PLAY -> handlePlay(engine, command.primaryIndex());
            case END -> handleEndTurn(engine);
            case UNDO -> handleUndo(engine);
            case EMPTY -> engine.getRenderer().renderMessage("Enter a command (type 'help' for options).");
            default -> engine.getRenderer().renderMessage("Command '" + command.rawVerb()
                    + "' is not available during combat. Type 'help' to see valid commands.");
        }
    }

    private void handlePlay(GameEngine engine, int cardNumber) {
        try {
            PlayCardCommand command = new PlayCardCommand(
                    engine.getPlayer(),
                    engine.getCurrentEnemy(),
                    cardNumber - 1,
                    engine.getEventBus(),
                    engine.getStatsTracker()
            );
            engine.getCommandHistory().executeCommand(command);

            if (!engine.getCurrentEnemy().isAlive()) {
                engine.onEnemyDefeated();
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            engine.getRenderer().renderMessage("Cannot play card: " + e.getMessage());
        }
    }

    private void handleEndTurn(GameEngine engine) {
        EndTurnCommand command = new EndTurnCommand(
                engine.getPlayer(),
                engine.getTurnNumber(),
                engine.getEventBus()
        );
        engine.getCommandHistory().executeCommand(command);
        engine.setState(new EnemyTurnState());
    }

    private void handleUndo(GameEngine engine) {
        engine.getCommandHistory().undoLast().ifPresentOrElse(
                undone -> engine.getRenderer().renderMessage("Undid: " + undone.getDescription()),
                () -> engine.getRenderer().renderMessage("Nothing to undo this turn.")
        );
    }
}