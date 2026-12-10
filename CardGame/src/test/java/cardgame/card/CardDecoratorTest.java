package cardgame.card;

import cardgame.ai.AggressiveAI;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CardDecoratorTest {

    private CardRegistry registry;
    private Player player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        registry = new CardRegistry();
        player = new Player("Hero", 50, 3, new Random(10));
        enemy = new Enemy("Goblin Raider", 40, new AggressiveAI(6));
    }

    @Test
    void damageBoostDecoratorIncreasesDamageAndUpdatesMetadata() {
        Card upgradedStrike = new DamageBoostDecorator(registry.create("Strike"), 3);

        assertEquals("Strike+", upgradedStrike.getName());
        assertEquals(1, upgradedStrike.getCost());
        assertEquals("Deal 6 damage [+3 Damage]", upgradedStrike.getDescription());

        upgradedStrike.play(player, enemy);
        assertEquals(31, enemy.getHp()); // 40 - (6 + 3)
    }

    @Test
    void damageBoostDecoratorScalesWithVulnerableAndMultiHitCards() {
        enemy.applyStatus(StatusEffect.VULNERABLE, 2);
        Card upgradedTwinStrike = new DamageBoostDecorator(registry.create("Twin Strike"), 3);

        // Each hit is (5 + 3) = 8; with Vulnerable (1.5x) -> 12 damage twice = 24 total
        upgradedTwinStrike.play(player, enemy);

        assertEquals(16, enemy.getHp());
    }

    @Test
    void blockBoostDecoratorIncreasesBlockAndUpdatesMetadata() {
        Card upgradedDefend = new BlockBoostDecorator(registry.create("Defend"), 3);

        assertEquals("Defend+", upgradedDefend.getName());
        assertEquals(1, upgradedDefend.getCost());
        assertEquals("Gain 5 Block [+3 Block]", upgradedDefend.getDescription());

        upgradedDefend.play(player, enemy);
        assertEquals(8, player.getBlock());
    }

    @Test
    void costReductionDecoratorReducesCostAndClampsAtZero() {
        Card cheaperBash = new CostReductionDecorator(registry.create("Bash"), 1);
        assertEquals("Bash+", cheaperBash.getName());
        assertEquals(1, cheaperBash.getCost());
        assertEquals("Deal 8 damage and apply 2 Vulnerable [-1 Cost]", cheaperBash.getDescription());

        Card freeStrike = new CostReductionDecorator(registry.create("Strike"), 5);
        assertEquals(0, freeStrike.getCost());
    }

    @Test
    void stackingMultipleDecoratorsCombinesAllUpgrades() {
        Card ironWave = registry.create("Iron Wave"); // Cost 1, 5 dmg + 5 block
        Card stacked = new CostReductionDecorator(
                new BlockBoostDecorator(
                        new DamageBoostDecorator(ironWave, 4),
                        3
                ),
                1
        );

        assertEquals("Iron Wave+++", stacked.getName());
        assertEquals(0, stacked.getCost());
        assertTrue(stacked.getDescription().contains("[+4 Damage]"));
        assertTrue(stacked.getDescription().contains("[+3 Block]"));
        assertTrue(stacked.getDescription().contains("[-1 Cost]"));

        stacked.play(player, enemy);
        assertEquals(31, enemy.getHp());   // 5 + 4 = 9 damage
        assertEquals(8, player.getBlock()); // 5 + 3 = 8 block
    }

    @Test
    void copyDeepClonesEntireDecoratorChain() {
        Card original = new CostReductionDecorator(
                new DamageBoostDecorator(registry.create("Strike"), 3),
                1
        );

        Card cloned = original.copy();

        assertNotSame(original, cloned);
        assertInstanceOf(CostReductionDecorator.class, cloned);

        Card originalInner = ((CardDecorator) original).getWrappedCard();
        Card clonedInner = ((CardDecorator) cloned).getWrappedCard();
        assertNotSame(originalInner, clonedInner);
        assertInstanceOf(DamageBoostDecorator.class, clonedInner);

        Card originalBase = ((CardDecorator) originalInner).getWrappedCard();
        Card clonedBase = ((CardDecorator) clonedInner).getWrappedCard();
        assertNotSame(originalBase, clonedBase);

        assertEquals(original.getName(), cloned.getName());
        assertEquals(original.getCost(), cloned.getCost());
        assertEquals(original.getDescription(), cloned.getDescription());
    }

    @Test
    void invalidDecoratorArgumentsThrowIllegalArgumentException() {
        Card strike = registry.create("Strike");

        assertThrows(IllegalArgumentException.class, () -> new DamageBoostDecorator(null, 3));
        assertThrows(IllegalArgumentException.class, () -> new DamageBoostDecorator(strike, 0));
        assertThrows(IllegalArgumentException.class, () -> new BlockBoostDecorator(strike, -1));
        assertThrows(IllegalArgumentException.class, () -> new CostReductionDecorator(strike, 0));
    }
}