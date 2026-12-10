package cardgame.command;

import cardgame.ai.AggressiveAI;
import cardgame.card.CardRegistry;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.event.EventBus;
import cardgame.event.RelicListener;
import cardgame.event.StatsTrackerListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CommandHistoryTest {

    private CardRegistry registry;
    private Player player;
    private Enemy enemy;
    private EventBus eventBus;
    private StatsTrackerListener statsTracker;
    private CommandHistory history;

    @BeforeEach
    void setUp() {
        registry = new CardRegistry();
        player = new Player("Hero", 50, 3, new Random(21));
        player.getDeckManager().addCardToMasterDeck(registry.create("Strike"));
        player.getDeckManager().addCardToMasterDeck(registry.create("Defend"));
        player.getDeckManager().addCardToMasterDeck(registry.create("Bash"));
        player.getDeckManager().addCardToMasterDeck(registry.create("Pommel Strike"));
        player.getDeckManager().addCardToMasterDeck(registry.create("Iron Wave"));
        player.startEncounter();
        player.startTurn(5);

        enemy = new Enemy("Goblin Raider", 40, new AggressiveAI(6));
        eventBus = new EventBus();
        statsTracker = new StatsTrackerListener();
        eventBus.subscribe(new RelicListener(eventBus));
        eventBus.subscribe(statsTracker);
        history = new CommandHistory();
    }

    private int findHandIndex(String cardName) {
        var hand = player.getDeckManager().getHand();
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).getName().equals(cardName)) {
                return i;
            }
        }
        fail("Card not found in hand: " + cardName);
        return -1;
    }

    @Test
    void playCardCommandExecutesCardSpendsEnergyDiscardsAndPublishesEvents() {
        int strikeIndex = findHandIndex("Strike");

        history.executeCommand(new PlayCardCommand(player, enemy, strikeIndex, eventBus, statsTracker));

        assertEquals(2, player.getEnergy());
        assertEquals(34, enemy.getHp());
        assertEquals(4, player.getDeckManager().getHand().size());
        assertEquals(1, player.getDeckManager().getDiscardPile().size());
        assertEquals(1, statsTracker.getCardsPlayed());
        assertEquals(6, statsTracker.getTotalDamageDealt());
        assertEquals(1, history.getUndoDepth());
    }

    @Test
    void playCardCommandUndoRestoresPlayerEnemyDeckAndStats() {
        int bashIndex = findHandIndex("Bash");

        history.executeCommand(new PlayCardCommand(player, enemy, bashIndex, eventBus, statsTracker));
        assertEquals(1, player.getEnergy());
        assertEquals(32, enemy.getHp());
        assertEquals(2, enemy.getStatusTurns(StatusEffect.VULNERABLE));

        Optional<GameCommand> undone = history.undoLast();

        assertTrue(undone.isPresent());
        assertEquals("Play Bash", undone.get().getDescription());
        assertEquals(3, player.getEnergy());
        assertEquals(40, enemy.getHp());
        assertFalse(enemy.isVulnerable());
        assertEquals(5, player.getDeckManager().getHand().size());
        assertTrue(player.getDeckManager().getDiscardPile().isEmpty());
        assertEquals(0, statsTracker.getCardsPlayed());
        assertEquals(0, statsTracker.getTotalDamageDealt());
    }

    @Test
    void playCardCommandUndoRevertsCardDrawAndDiscardReshuffle() {
        // Play Defend first so discardPile has 1 card and drawPile is empty
        int defendIndex = findHandIndex("Defend");
        history.executeCommand(new PlayCardCommand(player, enemy, defendIndex, eventBus, statsTracker));
        assertEquals(4, player.getDeckManager().getHand().size());
        assertEquals(1, player.getDeckManager().getDiscardPile().size());

        // Play Pommel Strike (draws 1 card, forcing reshuffle of Defend from discard)
        int pommelIndex = findHandIndex("Pommel Strike");
        history.executeCommand(new PlayCardCommand(player, enemy, pommelIndex, eventBus, statsTracker));
        assertEquals(4, player.getDeckManager().getHand().size()); // -1 played, +1 drawn
        assertEquals(33, enemy.getHp());

        // Undo Pommel Strike -> restores hand before reshuffle and enemy HP
        history.undoLast();
        assertEquals(40, enemy.getHp());
        assertEquals(2, player.getEnergy());
        assertEquals(4, player.getDeckManager().getHand().size());
        assertEquals(1, player.getDeckManager().getDiscardPile().size());
        assertEquals("Defend", player.getDeckManager().getDiscardPile().getFirst().getName());
    }

    @Test
    void playCardCommandRejectsUnaffordableOrInvalidIndexWithoutMutatingState() {
        assertThrows(IllegalArgumentException.class, () ->
                history.executeCommand(new PlayCardCommand(player, enemy, 99, eventBus, statsTracker)));

        // Spend 2 energy on Bash -> 1 energy left
        history.executeCommand(new PlayCardCommand(player, enemy, findHandIndex("Bash"), eventBus, statsTracker));
        // Spend 1 energy on Strike -> 0 energy left
        history.executeCommand(new PlayCardCommand(player, enemy, findHandIndex("Strike"), eventBus, statsTracker));
        assertEquals(0, player.getEnergy());

        // Trying to play a 1-cost card with 0 energy must fail cleanly
        int defendIndex = findHandIndex("Defend");
        assertThrows(IllegalStateException.class, () ->
                history.executeCommand(new PlayCardCommand(player, enemy, defendIndex, eventBus, statsTracker)));

        assertEquals(2, history.getUndoDepth());
        assertEquals(3, player.getDeckManager().getHand().size());
    }

    @Test
    void commandHistoryUndoesMultipleCardPlaysInLifoOrder() {
        history.executeCommand(new PlayCardCommand(player, enemy, findHandIndex("Bash"), eventBus, statsTracker));
        // Enemy is Vulnerable (2), so Strike deals (int)(6 * 1.5) = 9 -> 40 - 8 - 9 = 23 HP
        history.executeCommand(new PlayCardCommand(player, enemy, findHandIndex("Strike"), eventBus, statsTracker));
        assertEquals(23, enemy.getHp());

        // Undo Strike first -> back to post-Bash state (32 HP, Vulnerable 2)
        history.undoLast();
        assertEquals(32, enemy.getHp());
        assertEquals(2, enemy.getStatusTurns(StatusEffect.VULNERABLE));
        assertEquals(1, player.getEnergy());

        // Undo Bash next -> back to start of turn
        history.undoLast();
        assertEquals(40, enemy.getHp());
        assertFalse(enemy.isVulnerable());
        assertEquals(3, player.getEnergy());
        assertFalse(history.canUndo());
    }

    @Test
    void endTurnCommandDiscardsHandTicksStatusesTriggersRelicsAndClearsUndoStack() {
        player.applyStatus(StatusEffect.VULNERABLE, 2);
        history.executeCommand(new PlayCardCommand(player, enemy, findHandIndex("Strike"), eventBus, statsTracker));
        assertTrue(history.canUndo());

        history.executeCommand(new EndTurnCommand(player, 1, eventBus));

        assertTrue(player.getDeckManager().getHand().isEmpty());
        assertEquals(5, player.getDeckManager().getDiscardPile().size());
        assertEquals(1, player.getStatusTurns(StatusEffect.VULNERABLE));
        assertEquals(RelicListener.IRON_CHARM_BLOCK, player.getBlock()); // Iron Charm triggered (0 block)
        assertEquals(1, statsTracker.getTurnsEnded());
        assertFalse(history.canUndo()); // Cannot undo previous turn's cards
    }

    @Test
    void endTurnCommandThrowsIfUndoIsCalledDirectly() {
        EndTurnCommand endTurn = new EndTurnCommand(player, 1, eventBus);
        assertFalse(endTurn.isUndoable());
        assertThrows(UnsupportedOperationException.class, endTurn::undo);
    }

    @Test
    void undoLastReturnsEmptyWhenUndoStackIsEmpty() {
        assertFalse(history.canUndo());
        assertTrue(history.undoLast().isEmpty());
    }
}