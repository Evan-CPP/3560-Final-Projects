package cardgame.core;

import cardgame.ai.AggressiveAI;
import cardgame.ai.DefensiveAI;
import cardgame.ai.PatternCycleAI;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTest {

    private static class TestTarget extends Combatant {
        TestTarget(int maxHp) {
            super("Hero", maxHp);
        }
    }

    @Test
    void executeIntentAppliesDamageBlockAndDebuff() {
        EnemyIntent combo = EnemyIntent.attackAndDebuff(8, StatusEffect.VULNERABLE, 2);
        Enemy drake = new Enemy("Ashen Drake", 50, new PatternCycleAI(List.of(combo)));
        TestTarget hero = new TestTarget(50);

        int hpLost = drake.executeIntent(hero);

        assertEquals(8, hpLost);
        assertEquals(42, hero.getHp());
        assertEquals(2, hero.getStatusTurns(StatusEffect.VULNERABLE));
    }

    @Test
    void executeIntentAppliesVulnerableMultiplierAndRespectsTargetBlock() {
        Enemy goblin = new Enemy("Goblin Raider", 30, new AggressiveAI(8));
        TestTarget hero = new TestTarget(50);
        hero.applyStatus(StatusEffect.VULNERABLE, 1);
        hero.gainBlock(5);

        // 8 * 1.5 = 12 incoming damage; 5 absorbed by block -> 7 HP lost
        int hpLost = goblin.executeIntent(hero);

        assertEquals(7, hpLost);
        assertEquals(0, hero.getBlock());
        assertEquals(43, hero.getHp());
    }

    @Test
    void executeIntentGrantsEnemyBlockWhenDefending() {
        Enemy automaton = new Enemy("Iron Automaton", 40, new DefensiveAI(6, 9));
        TestTarget hero = new TestTarget(50);

        int hpLost = automaton.executeIntent(hero);

        assertEquals(0, hpLost);
        assertEquals(9, automaton.getBlock());
        assertEquals(50, hero.getHp());
    }

    @Test
    void swappingAiStrategyUpdatesCurrentIntentImmediately() {
        Enemy enemy = new Enemy("Shapeshifter", 40, new AggressiveAI(7));
        assertEquals(EnemyIntent.attack(7), enemy.getCurrentIntent());

        enemy.setAi(new DefensiveAI(5, 10));
        assertEquals(EnemyIntent.defend(10), enemy.getCurrentIntent());
        assertEquals("Defensive", enemy.getAi().getStrategyName());
    }

    @Test
    void advanceIntentAndRestoreEnemyStateWorkDeterministically() {
        Enemy goblin = new Enemy("Goblin Raider", 30, new AggressiveAI(6));
        EnemyIntent turnZeroIntent = goblin.getCurrentIntent();

        goblin.advanceIntent();
        goblin.advanceIntent();
        goblin.takeDamage(12);

        assertEquals(2, goblin.getTurnIndex());
        assertEquals(EnemyIntent.IntentType.ATTACK_AND_DEBUFF, goblin.getCurrentIntent().type());

        goblin.restoreEnemyState(30, 4, Map.of(StatusEffect.VULNERABLE, 1), 0, turnZeroIntent);

        assertEquals(30, goblin.getHp());
        assertEquals(4, goblin.getBlock());
        assertEquals(1, goblin.getStatusTurns(StatusEffect.VULNERABLE));
        assertEquals(0, goblin.getTurnIndex());
        assertEquals(turnZeroIntent, goblin.getCurrentIntent());
    }
}