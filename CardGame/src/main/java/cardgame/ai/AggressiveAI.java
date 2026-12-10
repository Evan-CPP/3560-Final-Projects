package cardgame.ai;

import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;
import cardgame.core.StatusEffect;

public class AggressiveAI implements EnemyAI {
    private final int baseDamage;

    public AggressiveAI(int baseDamage) {
        if (baseDamage <= 0) {
            throw new IllegalArgumentException("Base damage must be positive.");
        }
        this.baseDamage = baseDamage;
    }

    @Override
    public EnemyIntent chooseIntent(Enemy self, int turnIndex) {
        if (turnIndex % 3 == 2) {
            return EnemyIntent.attackAndDebuff(baseDamage + 2, StatusEffect.VULNERABLE, 1);
        }
        return EnemyIntent.attack(baseDamage);
    }

    @Override
    public String getStrategyName() {
        return "Aggressive";
    }
}