package cardgame.core;

import cardgame.ai.EnemyAI;

import java.util.Map;

public class Enemy extends Combatant {
    private EnemyAI ai;
    private int turnIndex;
    private EnemyIntent currentIntent;

    public Enemy(String name, int maxHp, EnemyAI ai) {
        super(name, maxHp);
        if (ai == null) {
            throw new IllegalArgumentException("Enemy AI must not be null.");
        }
        this.ai = ai;
        this.turnIndex = 0;
        this.currentIntent = ai.chooseIntent(this, turnIndex);
    }

    public EnemyAI getAi() {
        return ai;
    }

    public void setAi(EnemyAI newAi) {
        if (newAi == null) {
            throw new IllegalArgumentException("Enemy AI must not be null.");
        }
        this.ai = newAi;
        this.currentIntent = ai.chooseIntent(this, turnIndex);
    }

    public int getTurnIndex() {
        return turnIndex;
    }

    public EnemyIntent getCurrentIntent() {
        return currentIntent;
    }

    /**
     * Advances to the next turn and calculates the next telegraphed intent.
     */
    public void advanceIntent() {
        turnIndex++;
        currentIntent = ai.chooseIntent(this, turnIndex);
    }

    /**
     * Resolves the enemy's current telegraphed intent against the target combatant.
     *
     * @return actual HP lost by the target
     */
    public int executeIntent(Combatant target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }

        int actualHpLost = 0;

        if (currentIntent.block() > 0) {
            gainBlock(currentIntent.block());
        }

        if (currentIntent.damage() > 0) {
            int rawDamage = currentIntent.damage();
            int finalDamage = target.isVulnerable() ? (int) (rawDamage * 1.5) : rawDamage;
            actualHpLost = target.takeDamage(finalDamage);
        }

        if (currentIntent.debuff() != null && currentIntent.debuffTurns() > 0) {
            target.applyStatus(currentIntent.debuff(), currentIntent.debuffTurns());
        }

        return actualHpLost;
    }

    public void restoreEnemyState(
            int hp,
            int block,
            Map<StatusEffect, Integer> savedStatuses,
            int savedTurnIndex,
            EnemyIntent savedIntent
    ) {
        restoreState(hp, block, savedStatuses);
        this.turnIndex = Math.max(0, savedTurnIndex);
        this.currentIntent = (savedIntent != null)
                ? savedIntent
                : ai.chooseIntent(this, this.turnIndex);
    }
}