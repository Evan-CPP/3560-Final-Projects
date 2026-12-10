package wordduel.match.validation;

import wordduel.match.model.Match;

/**
 * CHAIN OF RESPONSIBILITY PATTERN:
 * Base handler linking sequential word-validation rules together.
 * Each concrete handler either rejects the word immediately or forwards it to the next link.
 */
public abstract class WordValidationHandler {

    private WordValidationHandler next;

    public WordValidationHandler setNext(WordValidationHandler next) {
        this.next = next;
        return next;
    }

    public abstract ValidationResult validate(Match match, String word);

    protected ValidationResult passToNext(Match match, String word) {
        if (next == null) {
            return ValidationResult.ok(null);
        }
        return next.validate(match, word);
    }
}
