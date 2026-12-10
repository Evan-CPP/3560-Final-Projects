package cardgame.ai;

import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;
import cardgame.core.StatusEffect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnemyAITest {

    @Test
    void aggressiveAiAttacksNormallyAndDebuffsEveryThirdTurn() {
        AggressiveAI ai = new AggressiveAI(6);
        Enemy goblin = new Enemy("Goblin Raider", 30, ai);

        assertEquals(EnemyIntent.attack(6), ai.chooseIntent(goblin, 0));
        assertEquals(EnemyIntent.attack(6), ai.chooseIntent(goblin, 1));
        assertEquals(
                EnemyIntent.attackAndDebuff(8, StatusEffect.VULNERABLE, 1),
                ai.chooseIntent(goblin, 2)
        );
        assertEquals(EnemyIntent.attack(6), ai.chooseIntent(goblin, 3));
    }

    @Test
    void defensiveAiAlternatesAndBoostsBlockAtHalfHpOrBelow() {
        DefensiveAI ai = new DefensiveAI(6, 8);
        Enemy automaton = new Enemy("Iron Automaton", 40, ai);

        // Above 50% HP (40/40)
        assertEquals(EnemyIntent.defend(8), ai.chooseIntent(automaton, 0));
        assertEquals(EnemyIntent.attackAndDefend(6, 4), ai.chooseIntent(automaton, 1));

        // Drop to 50% HP (20/40)
        automaton.takeDamage(20);
        assertEquals(EnemyIntent.defend(11), ai.chooseIntent(automaton, 0));
        assertEquals(EnemyIntent.attackAndDefend(6, 8), ai.chooseIntent(automaton, 1));
    }

    @Test
    void patternCycleAiRepeatsConfiguredIntentsInOrder() {
        List<EnemyIntent> script = List.of(
                EnemyIntent.attack(7),
                EnemyIntent.defend(9),
                EnemyIntent.attackAndDebuff(10, StatusEffect.VULNERABLE, 2)
        );
        PatternCycleAI ai = new PatternCycleAI(script);
        Enemy drake = new Enemy("Ashen Drake", 60, ai);

        assertEquals(script.get(0), ai.chooseIntent(drake, 0));
        assertEquals(script.get(1), ai.chooseIntent(drake, 1));
        assertEquals(script.get(2), ai.chooseIntent(drake, 2));
        assertEquals(script.get(0), ai.chooseIntent(drake, 3));
    }

    @Test
    void patternCycleAiRejectsEmptyPattern() {
        assertThrows(IllegalArgumentException.class, () -> new PatternCycleAI(List.of()));
    }
}