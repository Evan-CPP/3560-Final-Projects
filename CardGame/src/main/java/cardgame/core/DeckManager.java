package cardgame.core;

import cardgame.card.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class DeckManager {
    private final Random random;
    private final List<Card> masterDeck = new ArrayList<>();
    private final List<Card> drawPile = new ArrayList<>();
    private final List<Card> hand = new ArrayList<>();
    private final List<Card> discardPile = new ArrayList<>();

    public DeckManager() {
        this(new Random());
    }

    public DeckManager(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random instance must not be null.");
        }
        this.random = random;
    }

    public void addCardToMasterDeck(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card must not be null.");
        }
        masterDeck.add(card.copy());
    }

    public void replaceCardInMasterDeck(int index, Card upgradedCard) {
        if (upgradedCard == null) {
            throw new IllegalArgumentException("Upgraded card must not be null.");
        }
        if (index < 0 || index >= masterDeck.size()) {
            throw new IndexOutOfBoundsException("Invalid master deck index: " + index);
        }
        masterDeck.set(index, upgradedCard.copy());
    }

    /**
     * Resets combat piles from cloned copies of the master deck and shuffles the draw pile.
     */
    public void startEncounter() {
        drawPile.clear();
        hand.clear();
        discardPile.clear();
        for (Card card : masterDeck) {
            drawPile.add(card.copy());
        }
        Collections.shuffle(drawPile, random);
    }

    /**
     * Draws up to count cards into hand, reshuffling the discard pile if drawPile empties.
     *
     * @return actual number of cards drawn
     */
    public int drawCards(int count) {
        if (count <= 0) {
            return 0;
        }
        int drawn = 0;
        for (int i = 0; i < count; i++) {
            if (drawPile.isEmpty()) {
                if (discardPile.isEmpty()) {
                    break;
                }
                drawPile.addAll(discardPile);
                discardPile.clear();
                Collections.shuffle(drawPile, random);
            }
            hand.add(drawPile.removeFirst());
            drawn++;
        }
        return drawn;
    }

    public Card removeCardFromHand(int handIndex) {
        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IndexOutOfBoundsException("Invalid hand index: " + handIndex);
        }
        return hand.remove(handIndex);
    }

    public void discardCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card must not be null.");
        }
        discardPile.add(card);
    }

    public void discardHand() {
        discardPile.addAll(hand);
        hand.clear();
    }

    public List<Card> getMasterDeck() {
        return Collections.unmodifiableList(masterDeck);
    }

    public List<Card> getDrawPile() {
        return Collections.unmodifiableList(drawPile);
    }

    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    public List<Card> getDiscardPile() {
        return Collections.unmodifiableList(discardPile);
    }

    public List<Card> copyPile(List<Card> pile) {
        List<Card> copy = new ArrayList<>(pile.size());
        for (Card card : pile) {
            copy.add(card.copy());
        }
        return copy;
    }

    public void restorePiles(
            List<Card> savedMasterDeck,
            List<Card> savedDrawPile,
            List<Card> savedHand,
            List<Card> savedDiscardPile
    ) {
        replaceAllWithCopies(masterDeck, savedMasterDeck);
        replaceAllWithCopies(drawPile, savedDrawPile);
        replaceAllWithCopies(hand, savedHand);
        replaceAllWithCopies(discardPile, savedDiscardPile);
    }

    private void replaceAllWithCopies(List<Card> target, List<Card> source) {
        target.clear();
        if (source != null) {
            for (Card card : source) {
                target.add(card.copy());
            }
        }
    }
}