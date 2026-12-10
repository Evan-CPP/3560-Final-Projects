package wordduel.match.validation;

import org.junit.jupiter.api.Test;
import wordduel.match.dictionary.DictionaryClient;
import wordduel.match.model.DictionaryWord;
import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.ScoringMode;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class WordValidationChainTest {

    private WordValidationHandler buildChain(DictionaryClient dictionaryClient) {
        WordValidationHandler promptCheck = new PromptContainsHandler();
        promptCheck
                .setNext(new NotAlreadyUsedHandler())
                .setNext(new DictionaryLookupHandler(dictionaryClient));
        return promptCheck;
    }

    @Test
    void validWordPassesEntireChain() {
        Match match = new Match("WD-4001", new Player("Alice"), ScoringMode.SCRABBLE, "STR");
        DictionaryClient stubClient = word ->
                Optional.of(new DictionaryWord(word, "noun", "A space traveler."));

        ValidationResult result = buildChain(stubClient).validate(match, "astronaut");

        assertTrue(result.valid());
        assertNotNull(result.dictionaryWord());
        assertEquals("astronaut", result.dictionaryWord().word());
    }

    @Test
    void missingSyllableShortCircuitsBeforeCallingDictionary() {
        Match match = new Match("WD-4002", new Player("Alice"), ScoringMode.WORD_LENGTH, "STR");
        AtomicInteger apiCalls = new AtomicInteger(0);
        DictionaryClient countingClient = word -> {
            apiCalls.incrementAndGet();
            return Optional.of(new DictionaryWord(word, "noun", "A fruit."));
        };

        ValidationResult result = buildChain(countingClient).validate(match, "apple");

        assertFalse(result.valid());
        assertTrue(result.reason().contains("STR"));
        assertEquals(0, apiCalls.get(), "Dictionary API should not be called when syllable check fails");
    }

    @Test
    void nonAlphabeticWordIsRejectedBeforeDictionaryLookup() {
        Match match = new Match("WD-4003", new Player("Alice"), ScoringMode.WORD_LENGTH, "STR");
        AtomicInteger apiCalls = new AtomicInteger(0);
        DictionaryClient countingClient = word -> {
            apiCalls.incrementAndGet();
            return Optional.empty();
        };

        ValidationResult result = buildChain(countingClient).validate(match, "str123");

        assertFalse(result.valid());
        assertTrue(result.reason().contains("only English letters"));
        assertEquals(0, apiCalls.get());
    }

    @Test
    void alreadyUsedWordShortCircuitsBeforeCallingDictionary() {
        Match match = new Match("WD-4004", new Player("Alice"), ScoringMode.WORD_LENGTH, "STR");
        match.recordUsedWord("astronaut");

        AtomicInteger apiCalls = new AtomicInteger(0);
        DictionaryClient countingClient = word -> {
            apiCalls.incrementAndGet();
            return Optional.of(new DictionaryWord(word, "noun", "A space traveler."));
        };

        ValidationResult result = buildChain(countingClient).validate(match, "Astronaut");

        assertFalse(result.valid());
        assertTrue(result.reason().contains("already been used"));
        assertEquals(0, apiCalls.get());
    }

    @Test
    void unknownDictionaryWordFailsAtFinalLink() {
        Match match = new Match("WD-4005", new Player("Alice"), ScoringMode.WORD_LENGTH, "STR");
        DictionaryClient alwaysEmpty = word -> Optional.empty();

        ValidationResult result = buildChain(alwaysEmpty).validate(match, "strxqz");

        assertFalse(result.valid());
        assertTrue(result.reason().contains("not found in the dictionary"));
    }
}
