package cardgame.ai;

import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;

public class DefensiveAI implements EnemyAI {
    private final int attackDamage;
    private final int blockAmount;

    public DefensiveAI(int attackDamage, int blockAmount) {
        if (attackDamage <= 0 || blockAmount <= 0) {
            throw new IllegalArgumentException("Attack damage and block amount must be positive.");
        }
        this.attackDamage = attackDamage;
        this.blockAmount = blockAmount;
    }

    @Override
    public EnemyIntent chooseIntent(Enemy self, int turnIndex) {
        boolean lowHp = self.getHp() <= self.getMaxHp() / 2;

        if (turnIndex % 2 == 0) {
            int shield = lowHp ? blockAmount + 3 : blockAmount;
            return EnemyIntent.defend(shield);
        }

        int counterBlock = lowHp ? blockAmount : Math.max(1, blockAmount / 2);
        return EnemyIntent.attackAndDefend(attackDamage, counterBlock);
    }

    @Override
    public String getStrategyName() {
        return "Defensive";
    }
}