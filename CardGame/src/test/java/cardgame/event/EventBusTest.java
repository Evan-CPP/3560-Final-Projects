package cardgame.event;

import cardgame.card.CardRegistry;
import cardgame.core.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {

    private EventBus eventBus;
    private Player player;
    private CardRegistry registry;

    @BeforeEach
    void setUp() {
        eventBus = new EventBus();
        player = new Player("Hero", 50, 3, new Random(1));
        registry = new CardRegistry();
    }

    @Test
    void publishNotifiesGlobalAndTypeSpecificSubscribers() {
        List<GameEventType> globalReceived = new ArrayList<>();
        List<GameEventType> cardOnlyReceived = new ArrayList<>();

        eventBus.subscribe(e -> globalReceived.add(e.type()));
        eventBus.subscribe(GameEventType.CARD_PLAYED, e -> cardOnlyReceived.add(e.type()));

        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Strike")));
        eventBus.publish(GameEvent.turnEnded(player, 1));

        assertEquals(List.of(GameEventType.CARD_PLAYED, GameEventType.TURN_ENDED), globalReceived);
        assertEquals(List.of(GameEventType.CARD_PLAYED), cardOnlyReceived);
    }

    @Test
    void duplicateSubscriptionOnlyNotifiesListenerOncePerEvent() {
        List<String> received = new ArrayList<>();
        GameEventListener listener = e -> received.add(e.message());

        eventBus.subscribe(listener);
        eventBus.subscribe(listener);
        eventBus.subscribe(GameEventType.TURN_ENDED, listener);

        eventBus.publish(GameEvent.turnEnded(player, 1));

        assertEquals(1, received.size());
    }

    @Test
    void unsubscribeStopsFurtherNotifications() {
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;

        eventBus.subscribe(listener);
        eventBus.publish(GameEvent.turnEnded(player, 1));

        eventBus.unsubscribe(listener);
        eventBus.publish(GameEvent.turnEnded(player, 2));

        assertEquals(1, received.size());
    }

    @Test
    void listenerCanSafelyUnsubscribeDuringDispatch() {
        List<Integer> turns = new ArrayList<>();
        GameEventListener[] holder = new GameEventListener[1];
        holder[0] = event -> {
            turns.add(event.amount());
            eventBus.unsubscribe(holder[0]);
        };

        eventBus.subscribe(holder[0]);
        eventBus.publish(GameEvent.turnEnded(player, 1));
        eventBus.publish(GameEvent.turnEnded(player, 2));

        assertEquals(List.of(1), turns);
    }

    @Test
    void combatLogListenerRecordsAndPrintsFormattedEntries() {
        List<String> printedLines = new ArrayList<>();
        CombatLogListener logListener = new CombatLogListener(new cardgame.io.ConsoleIO() {
            @Override
            public String readLine() {
                return null;
            }

            @Override
            public void println(String message) {
                printedLines.add(message);
            }

            @Override
            public void print(String message) {
                printedLines.add(message);
            }
        });

        eventBus.subscribe(logListener);
        eventBus.publish(GameEvent.cardPlayed(player, registry.create("Strike")));
        eventBus.publish(GameEvent.relicTriggered(player, "Iron Charm", "Gained +3 Block."));

        assertEquals(2, logListener.getEntries().size());
        assertEquals("[LOG] Played Strike (Cost 1).", logListener.getEntries().get(0));
        assertEquals("[RELIC] [Iron Charm] Gained +3 Block.", logListener.getEntries().get(1));
        assertEquals(logListener.getEntries(), printedLines);
        assertEquals(1, logListener.getRecentEntries(1).size());
    }

    @Test
    void invalidArgumentsThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> eventBus.subscribe(null));
        assertThrows(IllegalArgumentException.class, () -> eventBus.subscribe(null, e -> {}));
        assertThrows(IllegalArgumentException.class, () -> eventBus.publish(null));
    }
}