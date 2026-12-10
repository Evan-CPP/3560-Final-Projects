package cardgame.core;

import cardgame.card.BaseCard;
import cardgame.card.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DeckManagerTest {

    private DeckManager deckManager;

    private Card dummyCard(String name) {
        return new BaseCard(name, 1, "Test card " + name, (p, e, bd, bb) -> {});
    }

    @BeforeEach
    void setUp() {
        deckManager = new DeckManager(new Random(42));
        for (int i = 1; i <= 6; i++) {
            deckManager.addCardToMasterDeck(dummyCard("Card " + i));
        }
    }

    @Test
    void startEncounterCopiesMasterDeckIntoDrawPile() {
        deckManager.startEncounter();

        assertEquals(6, deckManager.getMasterDeck().size());
        assertEquals(6, deckManager.getDrawPile().size());
        assertTrue(deckManager.getHand().isEmpty());
        assertTrue(deckManager.getDiscardPile().isEmpty());
    }

    @Test
    void drawCardsMovesCardsFromDrawPileToHand() {
        deckManager.startEncounter();

        int drawn = deckManager.drawCards(4);

        assertEquals(4, drawn);
        assertEquals(4, deckManager.getHand().size());
        assertEquals(2, deckManager.getDrawPile().size());
    }

    @Test
    void drawCardsReshufflesDiscardPileWhenDrawPileRunsEmpty() {
        deckManager.startEncounter();
        deckManager.drawCards(5);
        deckManager.discardHand(); // 5 in discard, 1 left in draw

        int drawn = deckManager.drawCards(3); // draws 1, reshuffles 5, draws 2 more

        assertEquals(3, drawn);
        assertEquals(3, deckManager.getHand().size());
        assertEquals(3, deckManager.getDrawPile().size());
        assertTrue(deckManager.getDiscardPile().isEmpty());
    }

    @Test
    void drawCardsStopsGracefullyWhenAllPilesAreEmpty() {
        deckManager.startEncounter();

        int drawn = deckManager.drawCards(10); // only 6 exist

        assertEquals(6, drawn);
        assertEquals(6, deckManager.getHand().size());
        assertTrue(deckManager.getDrawPile().isEmpty());
        assertTrue(deckManager.getDiscardPile().isEmpty());
    }

    @Test
    void replaceCardInMasterDeckUpdatesCardForFutureEncounters() {
        Card upgraded = dummyCard("Strike+");

        deckManager.replaceCardInMasterDeck(0, upgraded);
        deckManager.startEncounter();

        assertEquals("Strike+", deckManager.getMasterDeck().getFirst().getName());
        assertTrue(deckManager.getDrawPile().stream().anyMatch(c -> c.getName().equals("Strike+")));
    }

    @Test
    void restorePilesDeepCopiesAllPiles() {
        deckManager.startEncounter();
        deckManager.drawCards(2);
        List<Card> savedMaster = deckManager.copyPile(deckManager.getMasterDeck());
        List<Card> savedDraw = deckManager.copyPile(deckManager.getDrawPile());
        List<Card> savedHand = deckManager.copyPile(deckManager.getHand());
        List<Card> savedDiscard = deckManager.copyPile(deckManager.getDiscardPile());

        // Mutate piles
        deckManager.discardHand();
        deckManager.drawCards(3);
        assertEquals(3, deckManager.getHand().size());

        // Restore snapshot
        deckManager.restorePiles(savedMaster, savedDraw, savedHand, savedDiscard);

        assertEquals(6, deckManager.getMasterDeck().size());
        assertEquals(4, deckManager.getDrawPile().size());
        assertEquals(2, deckManager.getHand().size());
        assertTrue(deckManager.getDiscardPile().isEmpty());
        assertNotSame(savedHand.getFirst(), deckManager.getHand().getFirst());
    }
}