package cardgame.core;

import cardgame.ai.AggressiveAI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DamageCalculatorTest {

    private Enemy target;

    @BeforeEach
    void setUp() {
        target = new Enemy("Training Dummy", 50, new AggressiveAI(5));
    }

    @Test
    void calculateDamageWithoutVulnerableReturnsBasePlusBonus() {
        assertEquals(6, DamageCalculator.calculateDamage(6, target));
        assertEquals(9, DamageCalculator.calculateDamage(6, 3, target));
    }

    @Test
    void calculateDamageWithVulnerableAppliesFiftyPercentMultiplier() {
        target.applyStatus(StatusEffect.VULNERABLE, 2);

        // (7 + 0) * 1.5 = 10.5 -> truncated to 10
        assertEquals(10, DamageCalculator.calculateDamage(7, target));
        // (6 + 2) * 1.5 = 12
        assertEquals(12, DamageCalculator.calculateDamage(6, 2, target));
    }

    @Test
    void calculateDamageClampsNegativeCombinedDamageToZero() {
        target.applyStatus(StatusEffect.VULNERABLE, 1);

        assertEquals(0, DamageCalculator.calculateDamage(3, -5, target));
        assertEquals(0, DamageCalculator.calculateDamage(0, target));
    }

    @Test
    void applyDamageRespectsVulnerableAndTargetBlock() {
        target.applyStatus(StatusEffect.VULNERABLE, 1);
        target.gainBlock(4);

        // (8 + 0) * 1.5 = 12 incoming; 4 blocked -> 8 HP lost
        int hpLost = DamageCalculator.applyDamage(8, target);

        assertEquals(8, hpLost);
        assertEquals(0, target.getBlock());
        assertEquals(42, target.getHp());
    }

    @Test
    void calculateDamageRejectsNullTarget() {
        assertThrows(IllegalArgumentException.class, () -> DamageCalculator.calculateDamage(6, null));
        assertThrows(IllegalArgumentException.class, () -> DamageCalculator.applyDamage(6, 2, null));
    }
}