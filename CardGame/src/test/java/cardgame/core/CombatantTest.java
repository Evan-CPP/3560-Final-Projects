package cardgame.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CombatantTest {

    private static class DummyCombatant extends Combatant {
        DummyCombatant(String name, int maxHp) {
            super(name, maxHp);
        }
    }

    private Combatant combatant;

    @BeforeEach
    void setUp() {
        combatant = new DummyCombatant("Test Hero", 50);
    }

    @Test
    void takeDamageWithoutBlockReducesHpDirectly() {
        int lost = combatant.takeDamage(12);

        assertEquals(12, lost);
        assertEquals(38, combatant.getHp());
        assertTrue(combatant.isAlive());
    }

    @Test
    void takeDamagePartiallyAbsorbedByBlock() {
        combatant.gainBlock(5);

        int lost = combatant.takeDamage(12);

        assertEquals(7, lost);
        assertEquals(0, combatant.getBlock());
        assertEquals(43, combatant.getHp());
    }

    @Test
    void takeDamageFullyAbsorbedByBlockLeavesHpUnchanged() {
        combatant.gainBlock(10);

        int lost = combatant.takeDamage(6);

        assertEquals(0, lost);
        assertEquals(4, combatant.getBlock());
        assertEquals(50, combatant.getHp());
    }

    @Test
    void overkillDamageClampsHpAtZero() {
        int lost = combatant.takeDamage(80);

        assertEquals(50, lost);
        assertEquals(0, combatant.getHp());
        assertFalse(combatant.isAlive());
    }

    @Test
    void healClampsAtMaxHpAndIgnoresNonPositiveValues() {
        combatant.takeDamage(15);

        assertEquals(0, combatant.heal(-5));
        assertEquals(10, combatant.heal(10));
        assertEquals(45, combatant.getHp());

        assertEquals(5, combatant.heal(20));
        assertEquals(50, combatant.getHp());
    }

    @Test
    void statusEffectsAccumulateAndExpireOnTick() {
        combatant.applyStatus(StatusEffect.VULNERABLE, 1);
        combatant.applyStatus(StatusEffect.VULNERABLE, 1);

        assertTrue(combatant.isVulnerable());
        assertEquals(2, combatant.getStatusTurns(StatusEffect.VULNERABLE));

        combatant.tickStatuses();
        assertEquals(1, combatant.getStatusTurns(StatusEffect.VULNERABLE));
        assertTrue(combatant.isVulnerable());

        combatant.tickStatuses();
        assertEquals(0, combatant.getStatusTurns(StatusEffect.VULNERABLE));
        assertFalse(combatant.isVulnerable());
    }

    @Test
    void restoreStateResetsHpBlockAndCopiesStatusesSafely() {
        Map<StatusEffect, Integer> saved = new HashMap<>();
        saved.put(StatusEffect.VULNERABLE, 3);

        combatant.restoreState(22, 9, saved);
        saved.put(StatusEffect.VULNERABLE, 99); // Mutating external map must not affect combatant

        assertEquals(22, combatant.getHp());
        assertEquals(9, combatant.getBlock());
        assertEquals(3, combatant.getStatusTurns(StatusEffect.VULNERABLE));
    }

    @Test
    void enemyIntentDescribesEachActionClearly() {
        assertEquals("Attack for 8 damage", EnemyIntent.attack(8).describe());
        assertEquals("Gain 6 Block", EnemyIntent.defend(6).describe());
        assertEquals(
                "Attack for 7 damage + apply 2 Vulnerable",
                EnemyIntent.attackAndDebuff(7, StatusEffect.VULNERABLE, 2).describe()
        );
        assertEquals(
                "Attack for 6 damage + gain 5 Block",
                EnemyIntent.attackAndDefend(6, 5).describe()
        );
    }
}