package cardgame.memento;

import cardgame.ai.AggressiveAI;
import cardgame.card.Card;
import cardgame.card.CardRegistry;
import cardgame.card.DamageBoostDecorator;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.event.EventBus;
import cardgame.event.GameEvent;
import cardgame.event.StatsTrackerListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SaveManagerTest {

    private CardRegistry registry;
    private Player player;
    private Enemy enemy;
    private EventBus eventBus;
    private StatsTrackerListener statsTracker;
    private SaveManager saveManager;

    @BeforeEach
    void setUp() {
        registry = new CardRegistry();
        player = new Player("Hero", 50, 3, new Random(12));
        for (Card c : registry.createStarterDeck()) {
            player.getDeckManager().addCardToMasterDeck(c);
        }
        player.startEncounter();
        player.startTurn();

        enemy = new Enemy("Goblin Raider", 35, new AggressiveAI(6));
        eventBus = new EventBus();
        statsTracker = new StatsTrackerListener();
        eventBus.subscribe(statsTracker);
        saveManager = new SaveManager();
    }

    @Test
    void captureAndRestoreRevertsPlayerEnemyAndStatsState() {
        player.takeDamage(10); // 40 HP
        player.gainBlock(5);
        player.spendEnergy(1); // 2 energy
        enemy.takeDamage(8);   // 27 HP
        enemy.applyStatus(StatusEffect.VULNERABLE, 2);
        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Strike")));
        eventBus.publish(GameEvent.damageDealt(player, enemy, 8));

        GameMemento checkpoint = GameMemento.capture(
                "Encounter 1 - Turn 1", 0, 1, "PLAYER_TURN",
                player, enemy, List.of(), statsTracker.snapshot()
        );
        saveManager.save(checkpoint);

        // Mutate everything after saving
        player.takeDamage(25);
        player.endTurn();
        enemy.advanceIntent();
        enemy.takeDamage(20);
        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Defend")));

        // Load and restore
        GameMemento loaded = saveManager.loadLatest();
        loaded.restorePlayer(player);
        loaded.restoreEnemy(enemy);
        loaded.restoreStats(statsTracker);

        assertEquals(0, loaded.getEncounterIndex());
        assertEquals(1, loaded.getTurnNumber());
        assertEquals("PLAYER_TURN", loaded.getStateName());
        assertEquals(40, player.getHp());
        assertEquals(5, player.getBlock());
        assertEquals(2, player.getEnergy());
        assertEquals(5, player.getDeckManager().getHand().size());
        assertEquals(27, enemy.getHp());
        assertEquals(2, enemy.getStatusTurns(StatusEffect.VULNERABLE));
        assertEquals(0, enemy.getTurnIndex());
        assertEquals(1, statsTracker.getCardsPlayed());
        assertEquals(8, statsTracker.getTotalDamageDealt());
    }

    @Test
    void mementoIsolatesSavedStateFromLaterDeckUpgradesAndReloadsCleanlyTwice() {
        GameMemento checkpoint = GameMemento.capture(
                "Before Upgrade", 0, 1, "PLAYER_TURN",
                player, enemy, List.of(), statsTracker.snapshot()
        );
        saveManager.save(checkpoint);

        // Upgrade card in master deck and take damage
        Card upgraded = new DamageBoostDecorator(player.getDeckManager().getMasterDeck().getFirst(), 3);
        player.getDeckManager().replaceCardInMasterDeck(0, upgraded);
        player.takeDamage(20);

        // First load
        GameMemento firstLoad = saveManager.loadLatest();
        firstLoad.restorePlayer(player);
        assertEquals(50, player.getHp());
        assertEquals("Strike", player.getDeckManager().getMasterDeck().getFirst().getName());

        // Mutate again and verify second load from same checkpoint still restores cleanly
        player.takeDamage(15);
        GameMemento secondLoad = saveManager.loadLatest();
        secondLoad.restorePlayer(player);
        assertEquals(50, player.getHp());
        assertEquals(1, saveManager.getSaveCount());
    }

    @Test
    void saveManagerSupportsSavingOutsideCombatWithRewardChoices() {
        List<Card> rewards = registry.draftRewardChoices(3, new Random(7));
        GameMemento checkpoint = GameMemento.capture(
                "Reward Draft", 1, 0, "REWARD_DRAFT",
                player, null, rewards, statsTracker.snapshot()
        );
        saveManager.save(checkpoint);

        GameMemento loaded = saveManager.loadLatest();

        assertFalse(loaded.hasEnemy());
        assertEquals("REWARD_DRAFT", loaded.getStateName());
        assertEquals(3, loaded.getRewardChoices().size());
        assertNotSame(rewards.getFirst(), loaded.getRewardChoices().getFirst());
        assertEquals(rewards.getFirst().getName(), loaded.getRewardChoices().getFirst().getName());
    }

    @Test
    void saveManagerTracksMultipleCheckpointsAndReturnsMostRecent() {
        saveManager.save(GameMemento.capture("Save 1", 0, 1, "PLAYER_TURN", player, enemy, List.of(), null));
        saveManager.save(GameMemento.capture("Save 2", 0, 2, "PLAYER_TURN", player, enemy, List.of(), null));

        assertTrue(saveManager.hasSave());
        assertEquals(2, saveManager.getSaveCount());
        assertEquals("Save 2", saveManager.loadLatest().getLabel());
        assertEquals(2, saveManager.getAllCheckpoints().size());
    }

    @Test
    void loadLatestThrowsWhenNoSaveExistsAndClearEmptiesHistory() {
        assertFalse(saveManager.hasSave());
        assertThrows(IllegalStateException.class, () -> saveManager.loadLatest());

        saveManager.save(GameMemento.capture("Save 1", 0, 1, "PLAYER_TURN", player, enemy, List.of(), null));
        saveManager.clear();

        assertFalse(saveManager.hasSave());
        assertEquals(0, saveManager.getSaveCount());
    }

    @Test
    void captureRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () ->
                GameMemento.capture("", 0, 1, "PLAYER_TURN", player, enemy, List.of(), null));
        assertThrows(IllegalArgumentException.class, () ->
                GameMemento.capture("Valid", -1, 1, "PLAYER_TURN", player, enemy, List.of(), null));
        assertThrows(IllegalArgumentException.class, () ->
                GameMemento.capture("Valid", 0, 1, "PLAYER_TURN", null, enemy, List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> saveManager.save(null));
    }
}