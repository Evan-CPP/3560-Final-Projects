package cardgame.io;

import cardgame.card.Card;
import cardgame.core.DeckManager;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.event.StatsTrackerListener;

import java.util.List;

/**
 * Owns all terminal presentation and HUD formatting, decoupling UI layout from game logic.
 */
public class ConsoleRenderer {
    private static final String BANNER_LINE = "============================================================";
    private static final String DIVIDER_LINE = "------------------------------------------------------------";

    private final ConsoleIO io;

    public ConsoleRenderer(ConsoleIO io) {
        if (io == null) {
            throw new IllegalArgumentException("ConsoleIO must not be null.");
        }
        this.io = io;
    }

    public void renderWelcome() {
        io.println("=== Welcome to SpireLite (Terminal Deck-Builder) ===");
        io.println("Relics active: Iron Charm (+3 Block on unblocked turn end), Blood Vial (+4 HP on victory)");
    }

    public void renderPrompt() {
        io.print("> ");
    }

    public void renderMessage(String message) {
        io.println(message);
    }

    public void renderPlayerTurn(
            int encounterIndex,
            int totalEncounters,
            int turnNumber,
            Player player,
            Enemy enemy,
            int undoDepth
    ) {
        DeckManager deck = player.getDeckManager();

        io.println();
        io.println(BANNER_LINE);
        io.println("FLOOR " + (encounterIndex + 1) + "/" + totalEncounters
                + " | TURN " + turnNumber);
        io.println(BANNER_LINE);
        io.println("ENEMY : " + enemy.getName()
                + " | HP: " + enemy.getHp() + "/" + enemy.getMaxHp()
                + " | Block: " + enemy.getBlock()
                + formatStatusSuffix(enemy.getStatusTurns(StatusEffect.VULNERABLE)));
        io.println("INTENT: " + enemy.getCurrentIntent().describe()
                + " [" + enemy.getAi().getStrategyName() + " AI]");
        io.println(DIVIDER_LINE);
        io.println("PLAYER: " + player.getName()
                + " | HP: " + player.getHp() + "/" + player.getMaxHp()
                + " | Block: " + player.getBlock()
                + " | Energy: " + player.getEnergy() + "/" + player.getMaxEnergy()
                + formatStatusSuffix(player.getStatusTurns(StatusEffect.VULNERABLE)));
        io.println("PILES : Draw=" + deck.getDrawPile().size()
                + " | Discard=" + deck.getDiscardPile().size()
                + " | Undo Stack=" + undoDepth);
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

    public void renderEnemyTurnBanner(Enemy enemy) {
        io.println();
        io.println("--- Enemy Turn: " + enemy.getName() + " ---");
        io.println(enemy.getName() + " executes: " + enemy.getCurrentIntent().describe());
    }

    public void renderAllDamageBlocked(Player player) {
        io.println(player.getName() + " blocked all incoming damage!");
    }

    public void renderRewardDraft(int encounterIndex, Player player, List<Card> choices) {
        io.println();
        io.println(BANNER_LINE);
        io.println("REWARD DRAFT (Floor " + (encounterIndex + 1) + " Cleared!)");
        io.println(BANNER_LINE);
        io.println("Player HP: " + player.getHp() + "/" + player.getMaxHp());
        io.println("Choose ONE reward before ascending to the next floor:");
        io.println("Draft a new card:");
        for (int i = 0; i < choices.size(); i++) {
            io.println("  " + (i + 1) + ". " + choices.get(i).formatSummary());
        }
        io.println("Or upgrade an existing card in your master deck:");
        io.println("  upgrade <deck#> <damage|block|cost>  (+3 Damage, +3 Block, or -1 Cost)");
        io.println("Commands: pick <1-3> | upgrade <deck#> <damage|block|cost> | skip | deck | save | load | help | quit");
    }

    public void renderGameOver(
            boolean victory,
            int encounterIndex,
            int totalEncounters,
            Player player,
            StatsTrackerListener statsTracker
    ) {
        io.println();
        io.println(BANNER_LINE);
        if (victory) {
            io.println("VICTORY! You conquered all " + totalEncounters + " floors of SpireLite!");
        } else {
            io.println("DEFEAT! You fell on Floor " + (encounterIndex + 1) + ".");
        }
        io.println("Final HP: " + player.getHp() + "/" + player.getMaxHp());
        io.println(statsTracker.formatSummary());
        io.println(BANNER_LINE);
    }

    public void renderDeck(List<Card> masterDeck) {
        io.println();
        io.println("--- Master Deck (" + masterDeck.size() + " cards) ---");
        for (int i = 0; i < masterDeck.size(); i++) {
            io.println("  " + (i + 1) + ". " + masterDeck.get(i).formatSummary());
        }
    }

    public void renderHelp() {
        io.println();
        io.println("--- SpireLite Commands ---");
        io.println("  play <#>                            Play card # from your hand");
        io.println("  end                                 End your turn and let the enemy act");
        io.println("  undo                                Undo the last card played this turn");
        io.println("  deck                                Inspect all cards in your master deck");
        io.println("  save                                Save a checkpoint of the current state");
        io.println("  load                                Restore the most recently saved checkpoint");
        io.println("  pick <1-3>                          Draft a reward card between floors");
        io.println("  upgrade <deck#> <damage|block|cost> Upgrade a master deck card between floors");
        io.println("  skip                                Skip the reward between floors");
        io.println("  help                                Show this help text");
        io.println("  quit                                Exit the game");
    }

    private String formatStatusSuffix(int vulnerableTurns) {
        return (vulnerableTurns > 0) ? " | [Vulnerable: " + vulnerableTurns + "]" : "";
    }
}