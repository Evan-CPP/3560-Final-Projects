package cardgame.io;

import cardgame.ai.AggressiveAI;
import cardgame.card.Card;
import cardgame.card.CardRegistry;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.event.GameEvent;
import cardgame.event.StatsTrackerListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleRendererTest {

    private static class CapturingIO implements ConsoleIO {
        final List<String> lines = new ArrayList<>();

        @Override
        public String readLine() {
            return null;
        }

        @Override
        public void println(String message) {
            lines.add(message);
        }

        @Override
        public void print(String message) {
            lines.add(message);
        }

        String text() {
            return String.join("\n", lines);
        }
    }

    private CapturingIO io;
    private ConsoleRenderer renderer;
    private CardRegistry registry;
    private Player player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        io = new CapturingIO();
        renderer = new ConsoleRenderer(io);
        registry = new CardRegistry();
        player = new Player("Hero", 60, 3, new Random(5));
        for (Card c : registry.createStarterDeck()) {
            player.getDeckManager().addCardToMasterDeck(c);
        }
        player.startEncounter();
        enemy = new Enemy("Goblin Raider", 28, new AggressiveAI(6));
    }

    @Test
    void renderWelcomeDisplaysTitleAndRelicDescriptions() {
        renderer.renderWelcome();

        String out = io.text();
        assertTrue(out.contains("Welcome to SpireLite"));
        assertTrue(out.contains("Iron Charm"));
        assertTrue(out.contains("Blood Vial"));
    }

    @Test
    void renderPlayerTurnDisplaysStatsIntentStatusAndHand() {
        player.startTurn();
        enemy.applyStatus(StatusEffect.VULNERABLE, 2);

        renderer.renderPlayerTurn(0, 3, 1, player, enemy, 2);

        String out = io.text();
        assertTrue(out.contains("FLOOR 1/3 | TURN 1"));
        assertTrue(out.contains("Goblin Raider | HP: 28/28"));
        assertTrue(out.contains("[Vulnerable: 2]"));
        assertTrue(out.contains("INTENT: Attack for 6 damage [Aggressive AI]"));
        assertTrue(out.contains("PLAYER: Hero | HP: 60/60 | Block: 0 | Energy: 3/3"));
        assertTrue(out.contains("Undo Stack=2"));
        assertTrue(out.contains("1. "));
    }

    @Test
    void renderPlayerTurnDisplaysEmptyHandHintWhenHandIsEmpty() {
        // Player started encounter without drawing cards -> hand is empty
        renderer.renderPlayerTurn(1, 3, 2, player, enemy, 0);

        assertTrue(io.text().contains("Hand is empty"));
    }

    @Test
    void renderRewardDraftListsNumberedChoicesAndUpgradeSyntax() {
        List<Card> choices = registry.draftRewardChoices(3, new Random(9));

        renderer.renderRewardDraft(0, player, choices);

        String out = io.text();
        assertTrue(out.contains("REWARD DRAFT (Floor 1 Cleared!)"));
        assertTrue(out.contains("1. " + choices.get(0).getName()));
        assertTrue(out.contains("2. " + choices.get(1).getName()));
        assertTrue(out.contains("3. " + choices.get(2).getName()));
        assertTrue(out.contains("upgrade <deck#> <damage|block|cost>"));
    }

    @Test
    void renderGameOverFormatsVictoryAndDefeatWithRunStats() {
        StatsTrackerListener stats = new StatsTrackerListener();
        stats.onEvent(GameEvent.cardPlayed(player, registry.create("Strike")));
        stats.onEvent(GameEvent.damageDealt(player, enemy, 6));

        renderer.renderGameOver(true, 2, 3, player, stats);
        String victoryOut = io.text();
        assertTrue(victoryOut.contains("VICTORY! You conquered all 3 floors"));
        assertTrue(victoryOut.contains("Cards Played: 1"));

        io.lines.clear();
        renderer.renderGameOver(false, 1, 3, player, stats);
        String defeatOut = io.text();
        assertTrue(defeatOut.contains("DEFEAT! You fell on Floor 2."));
        assertTrue(defeatOut.contains("Damage Dealt: 6"));
    }

    @Test
    void renderDeckAndHelpDisplayMasterDeckAndCommands() {
        renderer.renderDeck(player.getDeckManager().getMasterDeck());
        renderer.renderHelp();

        String out = io.text();
        assertTrue(out.contains("Master Deck (10 cards)"));
        assertTrue(out.contains("1. Strike"));
        assertTrue(out.contains("SpireLite Commands"));
        assertTrue(out.contains("play <#>"));
        assertTrue(out.contains("upgrade <deck#> <damage|block|cost>"));
    }

    @Test
    void constructorRejectsNullConsoleIO() {
        assertThrows(IllegalArgumentException.class, () -> new ConsoleRenderer(null));
    }
}