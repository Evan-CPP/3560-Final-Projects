package cardgame.state;

import cardgame.card.BlockBoostDecorator;
import cardgame.card.Card;
import cardgame.card.CostReductionDecorator;
import cardgame.card.DamageBoostDecorator;
import cardgame.core.GameEngine;
import cardgame.io.ParsedCommand;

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
        engine.getRenderer().renderRewardDraft(
                engine.getEncounterIndex(),
                engine.getPlayer(),
                engine.getRewardChoices()
        );
    }

    @Override
    public void handleCommand(GameEngine engine, ParsedCommand command) {
        switch (command.type()) {
            case PICK -> handlePick(engine, command.primaryIndex());
            case UPGRADE -> handleUpgrade(engine, command.primaryIndex(), command.secondaryArg());
            case SKIP -> {
                engine.getRenderer().renderMessage("Skipped reward.");
                engine.advanceToNextEncounter();
            }
            case EMPTY -> engine.getRenderer().renderMessage(
                    "Choose a reward (pick <1-3>, upgrade <deck#> <damage|block|cost>, or skip).");
            default -> engine.getRenderer().renderMessage("Command '" + command.rawVerb()
                    + "' is not available during reward draft. Use pick <1-3>, upgrade <deck#> <damage|block|cost>, or skip.");
        }
    }

    private void handlePick(GameEngine engine, int choiceNum) {
        List<Card> choices = engine.getRewardChoices();

        if (choiceNum < 1 || choiceNum > choices.size()) {
            engine.getRenderer().renderMessage("Choice must be between 1 and " + choices.size() + ".");
            return;
        }

        Card drafted = choices.get(choiceNum - 1).copy();
        engine.getPlayer().getDeckManager().addCardToMasterDeck(drafted);
        engine.getRenderer().renderMessage("Added to deck: " + drafted.formatSummary());
        engine.advanceToNextEncounter();
    }

    private void handleUpgrade(GameEngine engine, int deckNumber, String upgradeType) {
        List<Card> masterDeck = engine.getPlayer().getDeckManager().getMasterDeck();

        if (deckNumber < 1 || deckNumber > masterDeck.size()) {
            engine.getRenderer().renderMessage("Deck card number must be between 1 and " + masterDeck.size() + ".");
            return;
        }

        Card target = masterDeck.get(deckNumber - 1);
        Card upgraded = switch (upgradeType) {
            case "damage" -> new DamageBoostDecorator(target, 3);
            case "block" -> new BlockBoostDecorator(target, 3);
            case "cost" -> new CostReductionDecorator(target, 1);
            default -> null;
        };

        if (upgraded == null) {
            engine.getRenderer().renderMessage(
                    "Unknown upgrade type '" + upgradeType + "'. Choose: damage, block, or cost.");
            return;
        }

        engine.getPlayer().getDeckManager().replaceCardInMasterDeck(deckNumber - 1, upgraded);
        engine.getRenderer().renderMessage("Upgraded card: " + target.getName() + " -> " + upgraded.formatSummary());
        engine.advanceToNextEncounter();
    }
}