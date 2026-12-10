package wordduel.match.service;

import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.TurnResult;
import wordduel.match.validation.ValidationResult;

import java.util.Locale;

/**
 * TEMPLATE METHOD PATTERN:
 * Defines the fixed skeleton for executing a player's turn while delegating
 * validation, damage calculation, syllable selection, and event publishing to subclasses.
 */
public abstract class TurnProcessor {

    public static final int INVALID_WORD_PENALTY = 5;

    public final TurnResult processTurn(Match match, String playerName, String submittedWord) {
        // Step 1: Verify the match is IN_PROGRESS and it is this player's turn
        match.getState().assertCanSubmitWord(match, playerName);

        String syllableBeforeTurn = match.getCurrentSyllable();
        String cleanedWord = submittedWord == null ? "" : submittedWord.trim().toLowerCase(Locale.ROOT);

        // Step 2: Run the Chain of Responsibility validation pipeline
        ValidationResult validation = validateWord(match, cleanedWord);

        int damageDealt = 0;
        int selfPenalty = 0;
        String definition = null;
        String outcomeMessage;

        // Step 3: Apply either opponent damage (valid) or self-penalty (invalid)
        if (validation.valid()) {
            damageDealt = calculateDamage(match, cleanedWord);
            Player opponent = match.getOpponentOf(playerName);
            opponent.takeDamage(damageDealt);
            match.recordUsedWord(cleanedWord);
            definition = validation.dictionaryWord() != null ? validation.dictionaryWord().definition() : null;
            outcomeMessage = String.format(
                    "%s played '%s' for %d damage! %s is now at %d HP.",
                    playerName, cleanedWord, damageDealt, opponent.getName(), opponent.getHp());
        } else {
            selfPenalty = INVALID_WORD_PENALTY;
            Player activePlayer = match.getPlayerByName(playerName);
            activePlayer.takeDamage(selfPenalty);
            outcomeMessage = String.format(
                    "%s failed (%s) and took -%d HP penalty! (%d HP left)",
                    playerName, validation.reason(), selfPenalty, activePlayer.getHp());
        }

        // Step 4: Advance turn counter, check for win, and rotate turn/syllable if still active
        match.incrementTurnCount();
        match.setLastActionSummary(outcomeMessage);
        match.getState().checkMatchCompletion(match);

        boolean finished = "FINISHED".equals(match.getStatusName());
        if (!finished) {
            match.switchTurn();
            match.setCurrentSyllable(pickNextSyllable(syllableBeforeTurn));
        }

        // Step 5: Publish asynchronous events to RabbitMQ
        publishEvents(match, playerName, cleanedWord, syllableBeforeTurn, validation.valid(), damageDealt, finished);

        return new TurnResult(
                validation.valid(),
                cleanedWord,
                match.getLastActionSummary(),
                damageDealt,
                selfPenalty,
                definition,
                finished,
                match.getWinnerName()
        );
    }

    protected abstract ValidationResult validateWord(Match match, String word);

    protected abstract int calculateDamage(Match match, String word);

    protected abstract String pickNextSyllable(String previousSyllable);

    protected abstract void publishEvents(
            Match match,
            String playerName,
            String word,
            String syllablePrompt,
            boolean wordAccepted,
            int damageDealt,
            boolean matchFinished
    );
}
