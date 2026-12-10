package cardgame.event;

import cardgame.ai.AggressiveAI;
import cardgame.card.CardRegistry;
import cardgame.core.Enemy;
import cardgame.core.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RelicAndStatsTest {

    private EventBus eventBus;
    private CombatLogListener combatLog;
    private RelicListener relicListener;
    private StatsTrackerListener statsTracker;
    private Player player;
    private Enemy enemy;
    private CardRegistry registry;

    @BeforeEach
    void setUp() {
        eventBus = new EventBus();
        combatLog = new CombatLogListener();
        relicListener = new RelicListener(eventBus);
        statsTracker = new StatsTrackerListener();

        eventBus.subscribe(combatLog);
        eventBus.subscribe(relicListener);
        eventBus.subscribe(statsTracker);

        player = new Player("Hero", 50, 3, new Random(3));
        enemy = new Enemy("Goblin Raider", 30, new AggressiveAI(6));
        registry = new CardRegistry();
    }

    @Test
    void ironCharmGrantsBlockWhenEndingTurnWithZeroBlock() {
        assertEquals(0, player.getBlock());

        eventBus.publish(GameEvent.turnEnded(player, 1));

        assertEquals(RelicListener.IRON_CHARM_BLOCK, player.getBlock());
        assertEquals(1, statsTracker.getRelicTriggers());
        assertTrue(combatLog.getEntries().stream().anyMatch(s -> s.contains("Iron Charm")));
    }

    @Test
    void ironCharmDoesNotTriggerWhenPlayerAlreadyHasBlock() {
        player.gainBlock(5);

        eventBus.publish(GameEvent.turnEnded(player, 1));

        assertEquals(5, player.getBlock());
        assertEquals(0, statsTracker.getRelicTriggers());
    }

    @Test
    void bloodVialHealsPlayerOnEnemyDefeatUpToMaxHp() {
        player.takeDamage(10); // 40 / 50 HP

        eventBus.publish(GameEvent.enemyDefeated(player, enemy));

        assertEquals(44, player.getHp());
        assertEquals(1, statsTracker.getEnemiesDefeated());
        assertEquals(1, statsTracker.getRelicTriggers());
        assertTrue(combatLog.getEntries().stream().anyMatch(s -> s.contains("Blood Vial")));
    }

    @Test
    void bloodVialDoesNotTriggerRelicEventWhenAlreadyAtFullHp() {
        assertEquals(50, player.getHp());

        eventBus.publish(GameEvent.enemyDefeated(player, enemy));

        assertEquals(50, player.getHp());
        assertEquals(1, statsTracker.getEnemiesDefeated());
        assertEquals(0, statsTracker.getRelicTriggers());
    }

    @Test
    void statsTrackerDistinguishesDamageDealtAndDamageTaken() {
        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Strike")));
        eventBus.publish(GameEvent.damageDealt(player, enemy, 6));
        eventBus.publish(GameEvent.damageDealt(enemy, player, 8));
        eventBus.publish(GameEvent.turnEnded(player, 1));

        assertEquals(1, statsTracker.getCardsPlayed());
        assertEquals(6, statsTracker.getTotalDamageDealt());
        assertEquals(8, statsTracker.getTotalDamageTaken());
        assertEquals(1, statsTracker.getTurnsEnded());
        assertTrue(statsTracker.formatSummary().contains("Damage Dealt: 6"));
        assertTrue(statsTracker.formatSummary().contains("Damage Taken: 8"));
    }

    @Test
    void statsSnapshotAndRestorePreserveAllCounters() {
        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Strike")));
        eventBus.publish(GameEvent.damageDealt(player, enemy, 9));
        StatsTrackerListener.StatsSnapshot checkpoint = statsTracker.snapshot();

        // Mutate stats after checkpoint
        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Defend")));
        eventBus.publish(GameEvent.damageDealt(enemy, player, 12));
        eventBus.publish(GameEvent.enemyDefeated(player, enemy));
        assertEquals(2, statsTracker.getCardsPlayed());

        // Restore checkpoint
        statsTracker.restore(checkpoint);

        assertEquals(1, statsTracker.getCardsPlayed());
        assertEquals(9, statsTracker.getTotalDamageDealt());
        assertEquals(0, statsTracker.getTotalDamageTaken());
        assertEquals(0, statsTracker.getEnemiesDefeated());
    }
}