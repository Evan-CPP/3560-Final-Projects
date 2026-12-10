package cardgame.state;

import cardgame.card.Card;
import cardgame.command.EndTurnCommand;
import cardgame.command.PlayCardCommand;
import cardgame.core.DeckManager;
import cardgame.core.Enemy;
import cardgame.core.GameEngine;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.io.ConsoleIO;
import cardgame.io.ParsedCommand;

import java.util.List;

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
        ConsoleIO io = engine.getIo();
        Player player = engine.getPlayer();
        Enemy enemy = engine.getCurrentEnemy();
        DeckManager deck = player.getDeckManager();

        io.println();
        io.println("============================================================");
        io.println("FLOOR " + (engine.getEncounterIndex() + 1) + "/" + engine.getTotalEncounters()
                + " | TURN " + engine.getTurnNumber());
        io.println("============================================================");
        io.println("ENEMY : " + enemy.getName()
                + " | HP: " + enemy.getHp() + "/" + enemy.getMaxHp()
                + " | Block: " + enemy.getBlock()
                + formatStatusSuffix(enemy.getStatusTurns(StatusEffect.VULNERABLE)));
        io.println("INTENT: " + enemy.getCurrentIntent().describe()
                + " [" + enemy.getAi().getStrategyName() + " AI]");
        io.println("------------------------------------------------------------");
        io.println("PLAYER: " + player.getName()
                + " | HP: " + player.getHp() + "/" + player.getMaxHp()
                + " | Block: " + player.getBlock()
                + " | Energy: " + player.getEnergy() + "/" + player.getMaxEnergy()
                + formatStatusSuffix(player.getStatusTurns(StatusEffect.VULNERABLE)));
        io.println("PILES : Draw=" + deck.getDrawPile().size()
                + " | Discard=" + deck.getDiscardPile().size()
                + " | Undo Stack=" + engine.getCommandHistory().getUndoDepth());
        io.println("HAND  :");

        List<Card> hand = deck.getHand();
        if (hand.isEmpty()) {
            io.println("  (Hand is empty - type 'end' to end your turn)");
        } else {
            for (int i = 0; i < hand.size(); i++) {
                io.println("  " + (i + 1) + ". " + hand.get(i).formatSummary());
            }
        }
        io.println("Commands: play <#> | end | undo | deck | save | load | help | quit");
    }

    @Override
    public void handleCommand(GameEngine engine, ParsedCommand command) {
        ConsoleIO io = engine.getIo();
        switch (command.type()) {
            case PLAY -> handlePlay(engine, command.primaryIndex());
            case END -> handleEndTurn(engine);
            case UNDO -> handleUndo(engine);
            case EMPTY -> io.println("Enter a command (type 'help' for options).");
            default -> io.println("Command '" + command.rawVerb()
                    + "' is not available during combat. Type 'help' to see valid commands.");
        }
    }

    private void handlePlay(GameEngine engine, int cardNumber) {
        ConsoleIO io = engine.getIo();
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
            io.println("Cannot play card: " + e.getMessage());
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
        ConsoleIO io = engine.getIo();
        engine.getCommandHistory().undoLast().ifPresentOrElse(
                undone -> io.println("Undid: " + undone.getDescription()),
                () -> io.println("Nothing to undo this turn.")
        );
    }

    private String formatStatusSuffix(int vulnerableTurns) {
        return (vulnerableTurns > 0) ? " | [Vulnerable: " + vulnerableTurns + "]" : "";
    }
}