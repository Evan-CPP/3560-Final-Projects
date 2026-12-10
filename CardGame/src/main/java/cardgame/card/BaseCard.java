package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public class BaseCard implements Card {
    private final String name;
    private final int cost;
    private final String description;
    private final CardEffect effect;

    public BaseCard(String name, int cost, String description, CardEffect effect) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Card name must not be blank.");
        }
        if (cost < 0) {
            throw new IllegalArgumentException("Card cost cannot be negative.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Card description must not be blank.");
        }
        if (effect == null) {
            throw new IllegalArgumentException("Card effect must not be null.");
        }
        this.name = name;
        this.cost = cost;
        this.description = description;
        this.effect = effect;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getCost() {
        return cost;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void play(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        effect.apply(player, target, bonusDamage, bonusBlock);
    }

    @Override
    public Card copy() {
        return new BaseCard(name, cost, description, effect);
    }

    @Override
    public String toString() {
        return formatSummary();
    }
}