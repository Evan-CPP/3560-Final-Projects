package wordduel.match.validation;

import wordduel.match.model.Match;

/**
 * Step 2 in the validation chain:
 * Rejects any word that has already been played earlier in this match.
 */
public class NotAlreadyUsedHandler extends WordValidationHandler {

    @Override
    public ValidationResult validate(Match match, String word) {
        if (match.hasUsedWord(word)) {
            return ValidationResult.fail("Word '" + word + "' has already been used in this match");
        }
        return passToNext(match, word);
    }
}
