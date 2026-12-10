package cardgame.core;

import cardgame.card.Card;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class Player extends Combatant {
    public static final int DEFAULT_HAND_SIZE = 5;

    private final int maxEnergy;
    private int energy;
    private final DeckManager deckManager;

    public Player(String name, int maxHp, int maxEnergy, DeckManager deckManager) {
        super(name, maxHp);
        if (maxEnergy <= 0) {
            throw new IllegalArgumentException("Max energy must be positive.");
        }
        if (deckManager == null) {
            throw new IllegalArgumentException("DeckManager must not be null.");
        }
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
        this.deckManager = deckManager;
    }

    public Player(String name, int maxHp, int maxEnergy, Random random) {
        this(name, maxHp, maxEnergy, new DeckManager(random));
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getEnergy() {
        return energy;
    }

    public DeckManager getDeckManager() {
        return deckManager;
    }

    public boolean canAfford(Card card) {
        return card != null && energy >= card.getCost();
    }

    public void spendEnergy(int cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative.");
        }
        if (cost > energy) {
            throw new IllegalStateException("Not enough energy. Needed " + cost + ", have " + energy + ".");
        }
        energy -= cost;
    }

    public void restoreEnergy() {
        energy = maxEnergy;
    }

    public int drawCards(int count) {
        return deckManager.drawCards(count);
    }

    /**
     * Prepares the player for a new tower encounter: resets block/statuses and shuffles deck.
     */
    public void startEncounter() {
        restoreState(getHp(), 0, Map.of());
        restoreEnergy();
        deckManager.startEncounter();
    }

    public void startTurn() {
        startTurn(DEFAULT_HAND_SIZE);
    }

    public void startTurn(int handSize) {
        clearBlock();
        restoreEnergy();
        deckManager.drawCards(handSize);
    }

    public void endTurn() {
        deckManager.discardHand();
        tickStatuses();
    }

    public void restorePlayerState(
            int hp,
            int block,
            Map<StatusEffect, Integer> savedStatuses,
            int savedEnergy,
            List<Card> savedMasterDeck,
            List<Card> savedDrawPile,
            List<Card> savedHand,
            List<Card> savedDiscardPile
    ) {
        restoreState(hp, block, savedStatuses);
        this.energy = Math.max(0, savedEnergy);
        deckManager.restorePiles(savedMasterDeck, savedDrawPile, savedHand, savedDiscardPile);
    }
}