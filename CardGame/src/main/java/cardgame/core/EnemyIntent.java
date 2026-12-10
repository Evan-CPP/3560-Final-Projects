package cardgame.core;

public record EnemyIntent(
        IntentType type,
        int damage,
        int block,
        StatusEffect debuff,
        int debuffTurns
) {
    public enum IntentType {
        ATTACK,
        DEFEND,
        ATTACK_AND_DEBUFF,
        ATTACK_AND_DEFEND
    }

    public static EnemyIntent attack(int damage) {
        return new EnemyIntent(IntentType.ATTACK, damage, 0, null, 0);
    }

    public static EnemyIntent defend(int block) {
        return new EnemyIntent(IntentType.DEFEND, 0, block, null, 0);
    }

    public static EnemyIntent attackAndDebuff(int damage, StatusEffect debuff, int debuffTurns) {
        return new EnemyIntent(IntentType.ATTACK_AND_DEBUFF, damage, 0, debuff, debuffTurns);
    }

    public static EnemyIntent attackAndDefend(int damage, int block) {
        return new EnemyIntent(IntentType.ATTACK_AND_DEFEND, damage, block, null, 0);
    }

    public String describe() {
        return switch (type) {
            case ATTACK -> "Attack for " + damage + " damage";
            case DEFEND -> "Gain " + block + " Block";
            case ATTACK_AND_DEBUFF ->
                    "Attack for " + damage + " damage + apply " + debuffTurns + " " + debuff.getDisplayName();
            case ATTACK_AND_DEFEND ->
                    "Attack for " + damage + " damage + gain " + block + " Block";
        };
    }
}