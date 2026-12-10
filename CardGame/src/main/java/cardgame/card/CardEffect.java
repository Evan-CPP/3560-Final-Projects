package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

@FunctionalInterface
public interface CardEffect {
    void apply(Player player, Enemy target, int bonusDamage, int bonusBlock);

    default void apply(Player player, Enemy target) {
        apply(player, target, 0, 0);
    }
}