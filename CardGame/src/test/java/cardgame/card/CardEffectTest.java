package cardgame.card;

import cardgame.ai.AggressiveAI;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CardEffectTest {

    private Player player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        player = new Player("Hero", 50, 3, new Random(1));
        for (int i = 0; i < 5; i++) {
            player.getDeckManager().addCardToMasterDeck(
                    new BaseCard("Strike", 1, "Deal 6 damage", new DealDamageEffect(6))
            );
        }
        player.startEncounter();
        enemy = new Enemy("Goblin Raider", 40, new AggressiveAI(6));
    }

    @Test
    void dealDamageEffectReducesEnemyHpAndIncludesBonusDamage() {
        CardEffect effect = new DealDamageEffect(6);

        effect.apply(player, enemy, 3, 0);

        assertEquals(31, enemy.getHp());
    }

    @Test
    void dealDamageEffectAppliesVulnerableMultiplierAndRespectsEnemyBlock() {
        enemy.applyStatus(StatusEffect.VULNERABLE, 2);
        enemy.gainBlock(4);
        CardEffect effect = new DealDamageEffect(8);

        // 8 * 1.5 = 12 incoming damage; 4 absorbed by block -> 8 HP lost
        effect.apply(player, enemy);

        assertEquals(0, enemy.getBlock());
        assertEquals(32, enemy.getHp());
    }

    @Test
    void gainBlockEffectAddsBaseAndBonusBlockToPlayer() {
        CardEffect effect = new GainBlockEffect(5);

        effect.apply(player, enemy, 0, 3);

        assertEquals(8, player.getBlock());
    }

    @Test
    void drawCardEffectDrawsCardsIntoPlayerHand() {
        CardEffect effect = new DrawCardEffect(2);

        effect.apply(player, enemy);

        assertEquals(2, player.getDeckManager().getHand().size());
        assertEquals(3, player.getDeckManager().getDrawPile().size());
    }

    @Test
    void applyVulnerableEffectAddsDebuffTurnsToEnemy() {
        CardEffect effect = new ApplyVulnerableEffect(2);

        effect.apply(player, enemy);

        assertTrue(enemy.isVulnerable());
        assertEquals(2, enemy.getStatusTurns(StatusEffect.VULNERABLE));
    }

    @Test
    void compositeEffectExecutesChildEffectsInOrder() {
        // Applying Vulnerable first causes the second effect's 8 damage to hit for 12
        CompositeEffect combo = new CompositeEffect(
                new ApplyVulnerableEffect(1),
                new DealDamageEffect(8),
                new GainBlockEffect(4)
        );

        combo.apply(player, enemy);

        assertEquals(28, enemy.getHp());
        assertEquals(1, enemy.getStatusTurns(StatusEffect.VULNERABLE));
        assertEquals(4, player.getBlock());
    }

    @Test
    void compositeEffectSupportsNestedComposites() {
        CompositeEffect offensivePair = new CompositeEffect(
                new DealDamageEffect(4),
                new DealDamageEffect(4)
        );
        CompositeEffect fullCardEffect = new CompositeEffect(
                offensivePair,
                new GainBlockEffect(5),
                new DrawCardEffect(1)
        );

        fullCardEffect.apply(player, enemy, 1, 2);

        // Two hits of (4 + 1) = 10 damage; block = 5 + 2 = 7; draw 1 card
        assertEquals(30, enemy.getHp());
        assertEquals(7, player.getBlock());
        assertEquals(1, player.getDeckManager().getHand().size());
    }

    @Test
    void invalidEffectArgumentsThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new DealDamageEffect(0));
        assertThrows(IllegalArgumentException.class, () -> new GainBlockEffect(-2));
        assertThrows(IllegalArgumentException.class, () -> new DrawCardEffect(0));
        assertThrows(IllegalArgumentException.class, () -> new ApplyVulnerableEffect(0));
        assertThrows(IllegalArgumentException.class, () -> new CompositeEffect(List.of()));
    }
}