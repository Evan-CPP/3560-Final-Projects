package cardgame.ai;

import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;
import cardgame.core.StatusEffect;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Encapsulates tower floor definitions and enemy AI strategy configuration.
 */
public class EncounterCatalog {
    private final List<Supplier<Enemy>> encounterFactories;

    public EncounterCatalog() {
        this(defaultEncounters());
    }

    public EncounterCatalog(List<Supplier<Enemy>> encounterFactories) {
        if (encounterFactories == null || encounterFactories.isEmpty()) {
            throw new IllegalArgumentException("Encounter catalog must contain at least one encounter.");
        }
        if (encounterFactories.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Encounter factory list cannot contain null entries.");
        }
        this.encounterFactories = List.copyOf(encounterFactories);
    }

    private static List<Supplier<Enemy>> defaultEncounters() {
        return List.of(
                () -> new Enemy("Goblin Raider", 28, new AggressiveAI(6)),
                () -> new Enemy("Iron Automaton", 38, new DefensiveAI(6, 7)),
                () -> new Enemy("Ashen Drake", 50, new PatternCycleAI(List.of(
                        EnemyIntent.attack(8),
                        EnemyIntent.attackAndDefend(6, 6),
                        EnemyIntent.attackAndDebuff(9, StatusEffect.VULNERABLE, 2)
                )))
        );
    }

    public int getTotalEncounters() {
        return encounterFactories.size();
    }

    public boolean isFinalEncounter(int index) {
        return index >= encounterFactories.size() - 1;
    }

    public Enemy createEncounter(int index) {
        if (index < 0 || index >= encounterFactories.size()) {
            throw new IllegalArgumentException("Invalid encounter index: " + index);
        }
        return encounterFactories.get(index).get();
    }
}