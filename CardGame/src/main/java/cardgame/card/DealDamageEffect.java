package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public class DealDamageEffect implements CardEffect {
    private final int baseDamage;

    public DealDamageEffect(int baseDamage) {
        if (baseDamage <= 0) {
            throw new IllegalArgumentException("Base damage must be positive.");
        }
        this.baseDamage = baseDamage;
    }

    public int getBaseDamage() {
        return baseDamage;
    }

    @Override
    public void apply(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        if (target == null) {
            throw new IllegalArgumentException("Target enemy must not be null.");
        }
        int rawDamage = Math.max(0, baseDamage + bonusDamage);
        int finalDamage = target.isVulnerable() ? (int) (rawDamage * 1.5) : rawDamage;
        target.takeDamage(finalDamage);
    }
}