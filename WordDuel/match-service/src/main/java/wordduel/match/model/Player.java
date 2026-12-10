package wordduel.match.model;

/**
 * Represents a participant in a Word Duel match and tracks their HP.
 */
public class Player {

    public static final int DEFAULT_MAX_HP = 50;

    private final String name;
    private final int maxHp;
    private int hp;

    public Player(String name) {
        this(name, DEFAULT_MAX_HP);
    }

    public Player(String name, int maxHp) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name is required");
        }
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp must be positive");
        }
        this.name = name.trim();
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        this.hp = Math.max(0, this.hp - amount);
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }
}
