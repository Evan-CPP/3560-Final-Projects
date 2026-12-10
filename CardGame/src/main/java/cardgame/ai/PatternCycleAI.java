package cardgame.ai;

import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;

import java.util.List;

public class PatternCycleAI implements EnemyAI {
    private final List<EnemyIntent> pattern;

    public PatternCycleAI(List<EnemyIntent> pattern) {
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("Pattern must contain at least one intent.");
        }
        this.pattern = List.copyOf(pattern);
    }

    @Override
    public EnemyIntent chooseIntent(Enemy self, int turnIndex) {
        int index = Math.floorMod(turnIndex, pattern.size());
        return pattern.get(index);
    }

    @Override
    public String getStrategyName() {
        return "Pattern Cycle";
    }
}