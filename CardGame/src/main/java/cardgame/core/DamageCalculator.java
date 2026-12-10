package cardgame.core;

/**
 * Single source of truth for combat damage calculation and application.
 */
public final class DamageCalculator {
    public static final double VULNERABLE_MULTIPLIER = 1.5;

    private DamageCalculator() {
    }

    public static int calculateDamage(int baseDamage, Combatant target) {
        return calculateDamage(baseDamage, 0, target);
    }

    public static int calculateDamage(int baseDamage, int bonusDamage, Combatant target) {
        if (target == null) {
            throw new IllegalArgumentException("Target combatant must not be null.");
        }
        int rawDamage = Math.max(0, baseDamage + bonusDamage);
        if (rawDamage == 0) {
            return 0;
        }
        return target.isVulnerable()
                ? (int) (rawDamage * VULNERABLE_MULTIPLIER)
                : rawDamage;
    }

    public static int applyDamage(int baseDamage, Combatant target) {
        return applyDamage(baseDamage, 0, target);
    }

    /**
     * Computes final modified damage and applies it to the target combatant.
     *
     * @return actual HP lost after Block absorption
     */
    public static int applyDamage(int baseDamage, int bonusDamage, Combatant target) {
        int finalDamage = calculateDamage(baseDamage, bonusDamage, target);
        return target.takeDamage(finalDamage);
    }
}