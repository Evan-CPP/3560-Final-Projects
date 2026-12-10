package wordduel.match.validation;

import wordduel.match.model.Match;

import java.util.Locale;

/**
 * Step 1 in the validation chain:
 * Ensures the submission is non-blank, letters-only, and contains the active syllable prompt.
 */
public class PromptContainsHandler extends WordValidationHandler {

    @Override
    public ValidationResult validate(Match match, String word) {
        if (word == null || word.isBlank()) {
            return ValidationResult.fail("Word cannot be blank");
        }

        String normalized = word.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("[A-Z]+")) {
            return ValidationResult.fail("Word must contain only English letters");
        }

        String syllable = match.getCurrentSyllable().toUpperCase(Locale.ROOT);
        if (!normalized.contains(syllable)) {
            return ValidationResult.fail(
                    "Word '" + word.trim() + "' does not contain the syllable '" + syllable + "'");
        }

        return passToNext(match, word.trim());
    }
}
