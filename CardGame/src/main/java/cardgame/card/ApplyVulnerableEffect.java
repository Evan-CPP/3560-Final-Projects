package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;

public class ApplyVulnerableEffect implements CardEffect {
    private final int turns;

    public ApplyVulnerableEffect(int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException("Vulnerable duration must be positive.");
        }
        this.turns = turns;
    }

    public int getTurns() {
        return turns;
    }

    @Override
    public void apply(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        if (target == null) {
            throw new IllegalArgumentException("Target enemy must not be null.");
        }
        target.applyStatus(StatusEffect.VULNERABLE, turns);
    }
}