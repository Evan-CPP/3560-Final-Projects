package cardgame.ai;

import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;

public interface EnemyAI {
    EnemyIntent chooseIntent(Enemy self, int turnIndex);

    String getStrategyName();
}