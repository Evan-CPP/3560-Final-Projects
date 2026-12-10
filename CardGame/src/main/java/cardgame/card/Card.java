package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public interface Card {
    String getName();

    int getCost();

    String getDescription();

    default void play(Player player, Enemy target) {
        play(player, target, 0, 0);
    }

    void play(Player player, Enemy target, int bonusDamage, int bonusBlock);

    /**
     * Prototype pattern: creates an independent copy of this card.
     */
    Card copy();

    default String formatSummary() {
        return getName() + " (Cost " + getCost() + ") - " + getDescription();
    }
}