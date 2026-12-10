package cardgame.core;

import cardgame.ai.AggressiveAI;
import cardgame.card.BaseCard;
import cardgame.card.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("Hero", 50, 3, new Random(7));
        for (int i = 0; i < 8; i++) {
            player.getDeckManager().addCardToMasterDeck(
                    new BaseCard("Strike", 1, "Deal 6 damage", (p, e, bd, bb) -> e.takeDamage(6 + bd))
            );
        }
    }

    @Test
    void startTurnClearsBlockRestoresEnergyAndDrawsFiveCards() {
        player.startEncounter();
        player.gainBlock(8);
        player.spendEnergy(2);

        player.startTurn();

        assertEquals(0, player.getBlock());
        assertEquals(3, player.getEnergy());
        assertEquals(5, player.getDeckManager().getHand().size());
        assertEquals(3, player.getDeckManager().getDrawPile().size());
    }

    @Test
    void spendEnergyDeductsCostAndRejectsUnaffordablePlay() {
        Card heavyCard = new BaseCard("Heavy Blow", 2, "Deal 12 damage", (p, e, bd, bb) -> {});

        assertTrue(player.canAfford(heavyCard));
        player.spendEnergy(heavyCard.getCost());
        assertEquals(1, player.getEnergy());

        assertFalse(player.canAfford(heavyCard));
        assertThrows(IllegalStateException.class, () -> player.spendEnergy(2));
    }

    @Test
    void startEncounterResetsBlockStatusesAndPreparesDeck() {
        player.gainBlock(10);
        player.applyStatus(StatusEffect.VULNERABLE, 2);
        player.takeDamage(15); // block absorbs 10, loses 5 HP -> 45 HP

        player.startEncounter();

        assertEquals(45, player.getHp());
        assertEquals(0, player.getBlock());
        assertFalse(player.isVulnerable());
        assertEquals(8, player.getDeckManager().getDrawPile().size());
    }

    @Test
    void baseCardCopyCreatesIndependentInstanceAndExecutesEffect() {
        Card original = new BaseCard("Strike", 1, "Deal 6 damage", (p, e, bd, bb) -> e.takeDamage(6 + bd));
        Card clone = original.copy();
        Enemy goblin = new Enemy("Goblin", 20, new AggressiveAI(5));

        assertNotSame(original, clone);
        assertEquals(original.getName(), clone.getName());
        assertEquals(original.getCost(), clone.getCost());

        clone.play(player, goblin, 3, 0);
        assertEquals(11, goblin.getHp());
    }

    @Test
    void endTurnDiscardsHandAndTicksStatuses() {
        player.startEncounter();
        player.startTurn();
        player.applyStatus(StatusEffect.VULNERABLE, 2);

        player.endTurn();

        assertTrue(player.getDeckManager().getHand().isEmpty());
        assertEquals(5, player.getDeckManager().getDiscardPile().size());
        assertEquals(1, player.getStatusTurns(StatusEffect.VULNERABLE));
    }

    @Test
    void restorePlayerStateRevertsStatsEnergyAndDeckPiles() {
        player.startEncounter();
        player.startTurn();

        List<Card> savedMaster = player.getDeckManager().copyPile(player.getDeckManager().getMasterDeck());
        List<Card> savedDraw = player.getDeckManager().copyPile(player.getDeckManager().getDrawPile());
        List<Card> savedHand = player.getDeckManager().copyPile(player.getDeckManager().getHand());
        List<Card> savedDiscard = player.getDeckManager().copyPile(player.getDeckManager().getDiscardPile());

        player.takeDamage(20);
        player.spendEnergy(3);
        player.endTurn();

        player.restorePlayerState(50, 4, Map.of(StatusEffect.VULNERABLE, 1), 3,
                savedMaster, savedDraw, savedHand, savedDiscard);

        assertEquals(50, player.getHp());
        assertEquals(4, player.getBlock());
        assertEquals(3, player.getEnergy());
        assertEquals(1, player.getStatusTurns(StatusEffect.VULNERABLE));
        assertEquals(5, player.getDeckManager().getHand().size());
        assertTrue(player.getDeckManager().getDiscardPile().isEmpty());
    }
}