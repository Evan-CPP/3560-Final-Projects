package wordduel.match.dictionary;

import wordduel.match.model.DictionaryWord;

import java.util.Optional;

/**
 * Common contract shared by the FreeDictionaryAdapter and CachingDictionaryProxy.
 */
public interface DictionaryClient {

    /**
     * Looks up an English word.
     *
     * @param word the word submitted by a player
     * @return Optional containing the DictionaryWord if valid, or empty if not found
     */
    Optional<DictionaryWord> lookup(String word);
}
