package wordduel.match.dictionary;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import wordduel.match.model.DictionaryWord;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PROXY PATTERN:
 * Wraps the real DictionaryClient with a thread-safe in-memory cache so repeated
 * word lookups are served locally without redundant public API calls.
 * Marked @Primary so Spring injects this proxy wherever DictionaryClient is requested.
 */
@Primary
@Component
public class CachingDictionaryProxy implements DictionaryClient {

    private final DictionaryClient delegate;
    private final Map<String, Optional<DictionaryWord>> cache = new ConcurrentHashMap<>();

    public CachingDictionaryProxy(@Qualifier("freeDictionaryAdapter") DictionaryClient delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<DictionaryWord> lookup(String word) {
        if (word == null || word.isBlank()) {
            return Optional.empty();
        }

        String key = word.trim().toLowerCase(Locale.ROOT);
        return cache.computeIfAbsent(key, delegate::lookup);
    }

    public int getCacheSize() {
        return cache.size();
    }
}
