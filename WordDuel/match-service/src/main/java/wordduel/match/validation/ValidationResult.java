package wordduel.match.validation;

import wordduel.match.model.DictionaryWord;

/**
 * Result returned by the Chain of Responsibility validation pipeline.
 */
public record ValidationResult(boolean valid, String reason, DictionaryWord dictionaryWord) {

    public static ValidationResult ok(DictionaryWord dictionaryWord) {
        return new ValidationResult(true, "Valid word", dictionaryWord);
    }

    public static ValidationResult fail(String reason) {
        return new ValidationResult(false, reason, null);
    }
}
