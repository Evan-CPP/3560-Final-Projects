package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public class DrawCardEffect implements CardEffect {
    private final int cardCount;

    public DrawCardEffect(int cardCount) {
        if (cardCount <= 0) {
            throw new IllegalArgumentException("Draw card count must be positive.");
        }
        this.cardCount = cardCount;
    }

    public int getCardCount() {
        return cardCount;
    }

    @Override
    public void apply(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        player.drawCards(cardCount);
    }
}