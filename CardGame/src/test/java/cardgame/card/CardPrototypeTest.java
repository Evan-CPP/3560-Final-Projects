package cardgame.card;

import cardgame.ai.AggressiveAI;
import cardgame.core.Enemy;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CardPrototypeTest {

    private CardRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new CardRegistry();
    }

    @Test
    void createReturnsIndependentCloneEachTime() {
        Card first = registry.create("Strike");
        Card second = registry.create("Strike");

        assertNotSame(first, second);
        assertEquals(first.getName(), second.getName());
        assertEquals(first.getCost(), second.getCost());
        assertEquals(first.getDescription(), second.getDescription());
    }

    @Test
    void createStarterDeckReturnsTenIndependentCardInstances() {
        List<Card> starterDeck = registry.createStarterDeck();

        assertEquals(10, starterDeck.size());
        assertEquals(5, starterDeck.stream().filter(c -> c.getName().equals("Strike")).count());
        assertEquals(4, starterDeck.stream().filter(c -> c.getName().equals("Defend")).count());
        assertEquals(1, starterDeck.stream().filter(c -> c.getName().equals("Bash")).count());

        // Verify distinct object references (no shared instances)
        for (int i = 0; i < starterDeck.size(); i++) {
            for (int j = i + 1; j < starterDeck.size(); j++) {
                assertNotSame(starterDeck.get(i), starterDeck.get(j));
            }
        }
    }

    @Test
    void draftRewardChoicesReturnsDistinctClonesDeterministicallyWithSeed() {
        List<Card> firstDraft = registry.draftRewardChoices(3, new Random(99));
        List<Card> secondDraft = registry.draftRewardChoices(3, new Random(99));

        assertEquals(3, firstDraft.size());
        Set<String> uniqueNames = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            uniqueNames.add(firstDraft.get(i).getName());
            assertEquals(firstDraft.get(i).getName(), secondDraft.get(i).getName());
            assertNotSame(firstDraft.get(i), secondDraft.get(i));
        }
        assertEquals(3, uniqueNames.size());
    }

    @Test
    void registerAllowsCustomPrototypeAndClonesOnCreate() {
        Card custom = new BaseCard("Spark", 0, "Deal 3 damage", new DealDamageEffect(3));
        registry.register("Spark", custom, false);

        Card created = registry.create("Spark");

        assertNotSame(custom, created);
        assertEquals("Spark", created.getName());
        assertEquals(0, created.getCost());
    }

    @Test
    void createUnknownCardThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> registry.create("NonExistentCard"));
    }

    @Test
    void registeredCompositeCardsExecuteAllEffectsCorrectly() {
        Player player = new Player("Hero", 50, 3, new Random(5));
        for (Card c : registry.createStarterDeck()) {
            player.getDeckManager().addCardToMasterDeck(c);
        }
        player.startEncounter();
        Enemy enemy = new Enemy("Goblin Raider", 35, new AggressiveAI(6));

        Card bash = registry.create("Bash");
        bash.play(player, enemy);
        assertEquals(27, enemy.getHp());
        assertEquals(2, enemy.getStatusTurns(StatusEffect.VULNERABLE));

        // Enemy is now Vulnerable, so Pommel Strike's 7 damage deals (int)(7 * 1.5) = 10 damage + draws 1 card
        Card pommel = registry.create("Pommel Strike");
        pommel.play(player, enemy);
        assertEquals(17, enemy.getHp());
        assertEquals(1, player.getDeckManager().getHand().size());
    }
}