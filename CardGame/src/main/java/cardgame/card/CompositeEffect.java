package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class CompositeEffect implements CardEffect {
    private final List<CardEffect> effects;

    public CompositeEffect(CardEffect... effects) {
        this(effects == null ? List.of() : Arrays.asList(effects));
    }

    public CompositeEffect(List<CardEffect> effects) {
        if (effects == null || effects.isEmpty()) {
            throw new IllegalArgumentException("CompositeEffect must contain at least one child effect.");
        }
        if (effects.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("CompositeEffect cannot contain null effects.");
        }
        this.effects = List.copyOf(effects);
    }

    public List<CardEffect> getEffects() {
        return effects;
    }

    @Override
    public void apply(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        for (CardEffect effect : effects) {
            effect.apply(player, target, bonusDamage, bonusBlock);
        }
    }
}