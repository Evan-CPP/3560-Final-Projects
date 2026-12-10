package cardgame.core;

import java.util.EnumMap;
import java.util.Map;

public abstract class Combatant {
    private final String name;
    private final int maxHp;
    private int hp;
    private int block;
    private final Map<StatusEffect, Integer> statuses;

    protected Combatant(String name, int maxHp) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Combatant name must not be blank.");
        }
        if (maxHp <= 0) {
            throw new IllegalArgumentException("Max HP must be positive.");
        }
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.block = 0;
        this.statuses = new EnumMap<>(StatusEffect.class);
    }

    public String getName() {
        return name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHp() {
        return hp;
    }

    public int getBlock() {
        return block;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void gainBlock(int amount) {
        if (amount > 0) {
            block += amount;
        }
    }

    public void clearBlock() {
        block = 0;
    }

    /**
     * Absorbs damage with current Block first, then subtracts any remainder from HP.
     *
     * @return actual HP lost
     */
    public int takeDamage(int incomingDamage) {
        if (incomingDamage <= 0 || hp == 0) {
            return 0;
        }
        int blocked = Math.min(block, incomingDamage);
        block -= blocked;

        int remainingDamage = incomingDamage - blocked;
        int actualHpLost = Math.min(hp, remainingDamage);
        hp -= actualHpLost;
        return actualHpLost;
    }

    /**
     * Restores HP up to maxHp.
     *
     * @return actual HP restored
     */
    public int heal(int amount) {
        if (amount <= 0 || hp == maxHp) {
            return 0;
        }
        int previousHp = hp;
        hp = Math.min(maxHp, hp + amount);
        return hp - previousHp;
    }

    public void applyStatus(StatusEffect effect, int turns) {
        if (effect != null && turns > 0) {
            statuses.merge(effect, turns, Integer::sum);
        }
    }

    public int getStatusTurns(StatusEffect effect) {
        return statuses.getOrDefault(effect, 0);
    }

    public boolean isVulnerable() {
        return getStatusTurns(StatusEffect.VULNERABLE) > 0;
    }

    /**
     * Decrements all active status durations by 1 turn and removes expired effects.
     */
    public void tickStatuses() {
        statuses.entrySet().removeIf(entry -> {
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                return true;
            }
            entry.setValue(remaining);
            return false;
        });
    }

    public Map<StatusEffect, Integer> getStatusesSnapshot() {
        return Map.copyOf(statuses);
    }

    public void restoreState(int hp, int block, Map<StatusEffect, Integer> savedStatuses) {
        this.hp = Math.clamp(hp, 0, maxHp);
        this.block = Math.max(0, block);
        this.statuses.clear();
        if (savedStatuses != null) {
            savedStatuses.forEach((effect, turns) -> {
                if (effect != null && turns != null && turns > 0) {
                    this.statuses.put(effect, turns);
                }
            });
        }
    }
}