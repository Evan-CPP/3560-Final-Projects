package cardgame.state;

import cardgame.card.BlockBoostDecorator;
import cardgame.card.Card;
import cardgame.card.CostReductionDecorator;
import cardgame.card.DamageBoostDecorator;
import cardgame.core.GameEngine;
import cardgame.io.ConsoleIO;

import java.util.List;

public class RewardDraftState implements GameState {
    public static final String STATE_NAME = "REWARD_DRAFT";

    @Override
    public String getStateName() {
        return STATE_NAME;
    }

    @Override
    public boolean requiresInput() {
        return true;
    }

    @Override
    public void render(GameEngine engine) {
        ConsoleIO io = engine.getIo();
        List<Card> choices = engine.getRewardChoices();

        io.println();
        io.println("============================================================");
        io.println("REWARD DRAFT (Floor " + (engine.getEncounterIndex() + 1) + " Cleared!)");
        io.println("============================================================");
        io.println("Player HP: " + engine.getPlayer().getHp() + "/" + engine.getPlayer().getMaxHp());
        io.println("Choose ONE reward before ascending to the next floor:");
        io.println("Draft a new card:");
        for (int i = 0; i < choices.size(); i++) {
            io.println("  " + (i + 1) + ". " + choices.get(i).formatSummary());
        }
        io.println("Or upgrade an existing card in your master deck:");
        io.println("  upgrade <deck#> <damage|block|cost>  (+3 Damage, +3 Block, or -1 Cost)");
        io.println("Commands: pick <1-3> | upgrade <deck#> <damage|block|cost> | skip | deck | save | load | help | quit");
    }

    @Override
    public void handleInput(GameEngine engine, String rawInput) {
        ConsoleIO io = engine.getIo();
        String trimmed = (rawInput == null) ? "" : rawInput.trim();
        if (trimmed.isEmpty()) {
            io.println("Choose a reward (pick <1-3>, upgrade <deck#> <damage|block|cost>, or skip).");
            return;
        }

        String[] parts = trimmed.split("\\s+");
        String verb = parts[0].toLowerCase();

        switch (verb) {
            case "pick" -> handlePick(engine, parts);
            case "upgrade" -> handleUpgrade(engine, parts);
            case "skip" -> {
                io.println("Skipped reward.");
                engine.advanceToNextEncounter();
            }
            case "deck" -> engine.printDeck();
            case "save" -> engine.saveCheckpoint();
            case "load" -> engine.loadCheckpoint();
            case "help" -> engine.printHelp();
            case "quit" -> {
                io.println("Exiting SpireLite. Thanks for playing!");
                engine.stop();
            }
            default -> io.println("Invalid reward command: '" + verb
                    + "'. Use pick <1-3>, upgrade <deck#> <damage|block|cost>, skip, or deck.");
        }
    }

    private void handlePick(GameEngine engine, String[] parts) {
        ConsoleIO io = engine.getIo();
        List<Card> choices = engine.getRewardChoices();
        if (parts.length < 2) {
            io.println("Usage: pick <1-" + choices.size() + ">");
            return;
        }

        int choiceNum;
        try {
            choiceNum = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            io.println("Invalid choice number: '" + parts[1] + "'.");
            return;
        }

        if (choiceNum < 1 || choiceNum > choices.size()) {
            io.println("Choice must be between 1 and " + choices.size() + ".");
            return;
        }

        Card drafted = choices.get(choiceNum - 1).copy();
        engine.getPlayer().getDeckManager().addCardToMasterDeck(drafted);
        io.println("Added to deck: " + drafted.formatSummary());
        engine.advanceToNextEncounter();
    }

    private void handleUpgrade(GameEngine engine, String[] parts) {
        ConsoleIO io = engine.getIo();
        if (parts.length < 3) {
            io.println("Usage: upgrade <deck#> <damage|block|cost> (use 'deck' to see card numbers)");
            return;
        }

        int deckNumber;
        try {
            deckNumber = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            io.println("Invalid deck card number: '" + parts[1] + "'.");
            return;
        }

        List<Card> masterDeck = engine.getPlayer().getDeckManager().getMasterDeck();
        if (deckNumber < 1 || deckNumber > masterDeck.size()) {
            io.println("Deck card number must be between 1 and " + masterDeck.size() + ".");
            return;
        }

        Card target = masterDeck.get(deckNumber - 1);
        String upgradeType = parts[2].toLowerCase();
        Card upgraded = switch (upgradeType) {
            case "damage" -> new DamageBoostDecorator(target, 3);
            case "block" -> new BlockBoostDecorator(target, 3);
            case "cost" -> new CostReductionDecorator(target, 1);
            default -> null;
        };

        if (upgraded == null) {
            io.println("Unknown upgrade type '" + parts[2] + "'. Choose: damage, block, or cost.");
            return;
        }

        engine.getPlayer().getDeckManager().replaceCardInMasterDeck(deckNumber - 1, upgraded);
        io.println("Upgraded card: " + target.getName() + " -> " + upgraded.formatSummary());
        engine.advanceToNextEncounter();
    }
}