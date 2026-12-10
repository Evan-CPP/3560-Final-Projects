package cardgame.card;

import cardgame.core.Enemy;
import cardgame.core.Player;

public class GainBlockEffect implements CardEffect {
    private final int baseBlock;

    public GainBlockEffect(int baseBlock) {
        if (baseBlock <= 0) {
            throw new IllegalArgumentException("Base block must be positive.");
        }
        this.baseBlock = baseBlock;
    }

    public int getBaseBlock() {
        return baseBlock;
    }

    @Override
    public void apply(Player player, Enemy target, int bonusDamage, int bonusBlock) {
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        int totalBlock = Math.max(0, baseBlock + bonusBlock);
        player.gainBlock(totalBlock);
    }
}