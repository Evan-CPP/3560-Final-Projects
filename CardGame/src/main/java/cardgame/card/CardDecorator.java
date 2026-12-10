package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public abstract class CardDecorator implements Card {
    protected final Card wrappedCard;

    protected CardDecorator(Card wrappedCard) {
        if (wrappedCard == null) {
            throw new IllegalArgumentException("Wrapped card must not be null.");
        }
        this.wrappedCard = wrappedCard;
    }

    public Card getWrappedCard() {
        return wrappedCard;
    }

    @Override
    public String getName() {
        return wrappedCard.getName();
    }

    @Override
    public int getCost() {
        return wrappedCard.getCost();
    }

    @Override
    public String getDescription() {
        return wrappedCard.getDescription();
    }

    @Override
    public void play(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        wrappedCard.play(player, target, bonusDamage, bonusBlock);
    }

    @Override
    public String toString() {
        return formatSummary();
    }
}