package cardgame.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Prototype Registry storing base card templates and cloning fresh instances on demand.
 */
public class CardRegistry {
    private final Map<String, Card> prototypes = new LinkedHashMap<>();
    private final List<String> rewardPoolKeys = new ArrayList<>();

    public CardRegistry() {
        registerDefaults();
    }

    private void registerDefaults() {
        // Starter cards
        register("Strike", new BaseCard(
                "Strike", 1, "Deal 6 damage",
                new DealDamageEffect(6)
        ), false);

        register("Defend", new BaseCard(
                "Defend", 1, "Gain 5 Block",
                new GainBlockEffect(5)
        ), false);

        register("Bash", new BaseCard(
                "Bash", 2, "Deal 8 damage and apply 2 Vulnerable",
                new CompositeEffect(
                        new DealDamageEffect(8),
                        new ApplyVulnerableEffect(2)
                )
        ), false);

        // Reward draft pool cards
        register("Iron Wave", new BaseCard(
                "Iron Wave", 1, "Deal 5 damage and gain 5 Block",
                new CompositeEffect(
                        new DealDamageEffect(5),
                        new GainBlockEffect(5)
                )
        ), true);

        register("Pommel Strike", new BaseCard(
                "Pommel Strike", 1, "Deal 7 damage and draw 1 card",
                new CompositeEffect(
                        new DealDamageEffect(7),
                        new DrawCardEffect(1)
                )
        ), true);

        register("Shrug It Off", new BaseCard(
                "Shrug It Off", 1, "Gain 8 Block and draw 1 card",
                new CompositeEffect(
                        new GainBlockEffect(8),
                        new DrawCardEffect(1)
                )
        ), true);

        register("Heavy Blade", new BaseCard(
                "Heavy Blade", 2, "Deal 14 damage",
                new DealDamageEffect(14)
        ), true);

        register("Quick Slash", new BaseCard(
                "Quick Slash", 0, "Deal 4 damage and draw 1 card",
                new CompositeEffect(
                        new DealDamageEffect(4),
                        new DrawCardEffect(1)
                )
        ), true);

        register("Twin Strike", new BaseCard(
                "Twin Strike", 1, "Deal 5 damage twice",
                new CompositeEffect(
                        new DealDamageEffect(5),
                        new DealDamageEffect(5)
                )
        ), true);

        register("Fortify", new BaseCard(
                "Fortify", 2, "Gain 14 Block",
                new GainBlockEffect(14)
        ), true);
    }

    public void register(String key, Card prototype, boolean includeInRewardPool) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Card key must not be blank.");
        }
        if (prototype == null) {
            throw new IllegalArgumentException("Card prototype must not be null.");
        }
        prototypes.put(key, prototype.copy());
        if (includeInRewardPool && !rewardPoolKeys.contains(key)) {
            rewardPoolKeys.add(key);
        }
    }

    public Card create(String key) {
        Card prototype = prototypes.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("Unknown card prototype: " + key);
        }
        return prototype.copy();
    }

    /**
     * Builds the standard 10-card starter deck: 5 Strikes, 4 Defends, 1 Bash.
     */
    public List<Card> createStarterDeck() {
        List<Card> deck = new ArrayList<>(10);
        for (int i = 0; i < 5; i++) {
            deck.add(create("Strike"));
        }
        for (int i = 0; i < 4; i++) {
            deck.add(create("Defend"));
        }
        deck.add(create("Bash"));
        return deck;
    }

    /**
     * Selects up to count distinct reward card clones using the provided Random instance.
     */
    public List<Card> draftRewardChoices(int count, Random random) {
        if (count <= 0) {
            throw new IllegalArgumentException("Draft count must be positive.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random instance must not be null.");
        }
        List<String> shuffledKeys = new ArrayList<>(rewardPoolKeys);
        Collections.shuffle(shuffledKeys, random);

        int limit = Math.min(count, shuffledKeys.size());
        List<Card> choices = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            choices.add(create(shuffledKeys.get(i)));
        }
        return choices;
    }

    public Set<String> getRegisteredCardNames() {
        return Collections.unmodifiableSet(prototypes.keySet());
    }
}