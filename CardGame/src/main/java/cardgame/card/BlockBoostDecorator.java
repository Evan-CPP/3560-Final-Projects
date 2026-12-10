package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public class BlockBoostDecorator extends CardDecorator {
    private final int extraBlock;

    public BlockBoostDecorator(Card wrappedCard, int extraBlock) {
        super(wrappedCard);
        if (extraBlock <= 0) {
            throw new IllegalArgumentException("Extra block must be positive.");
        }
        this.extraBlock = extraBlock;
    }

    public int getExtraBlock() {
        return extraBlock;
    }

    @Override
    public String getName() {
        return wrappedCard.getName() + "+";
    }

    @Override
    public String getDescription() {
        return wrappedCard.getDescription() + " [+" + extraBlock + " Block]";
    }

    @Override
    public void play(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        wrappedCard.play(player, target, bonusDamage, bonusBlock + extraBlock);
    }

    @Override
    public Card copy() {
        return new BlockBoostDecorator(wrappedCard.copy(), extraBlock);
    }
}