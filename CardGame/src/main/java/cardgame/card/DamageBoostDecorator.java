package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public class DamageBoostDecorator extends CardDecorator {
    private final int extraDamage;

    public DamageBoostDecorator(Card wrappedCard, int extraDamage) {
        super(wrappedCard);
        if (extraDamage <= 0) {
            throw new IllegalArgumentException("Extra damage must be positive.");
        }
        this.extraDamage = extraDamage;
    }

    public int getExtraDamage() {
        return extraDamage;
    }

    @Override
    public String getName() {
        return wrappedCard.getName() + "+";
    }

    @Override
    public String getDescription() {
        return wrappedCard.getDescription() + " [+" + extraDamage + " Damage]";
    }

    @Override
    public void play(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        wrappedCard.play(player, target, bonusDamage + extraDamage, bonusBlock);
    }

    @Override
    public Card copy() {
        return new DamageBoostDecorator(wrappedCard.copy(), extraDamage);
    }
}