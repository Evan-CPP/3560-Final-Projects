package wordduel.match.validation;

import wordduel.match.dictionary.DictionaryClient;
import wordduel.match.model.DictionaryWord;
import wordduel.match.model.Match;

import java.util.Optional;

/**
 * Step 3 (final link) in the validation chain:
 * Verifies the word exists in English using our DictionaryClient (CachingDictionaryProxy).
 */
public class DictionaryLookupHandler extends WordValidationHandler {

    private final DictionaryClient dictionaryClient;

    public DictionaryLookupHandler(DictionaryClient dictionaryClient) {
        this.dictionaryClient = dictionaryClient;
    }

    @Override
    public ValidationResult validate(Match match, String word) {
        Optional<DictionaryWord> found = dictionaryClient.lookup(word);
        if (found.isEmpty()) {
            return ValidationResult.fail("Word '" + word + "' was not found in the dictionary");
        }
        return ValidationResult.ok(found.get());
    }
}
