package wordduel.match.repository;

import org.springframework.stereotype.Repository;
import wordduel.match.model.Match;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe in-memory implementation of MatchRepository.
 * Can be swapped for a database-backed repository without changing MatchManager.
 */
@Repository
public class InMemoryMatchRepository implements MatchRepository {

    private final Map<String, Match> matches = new ConcurrentHashMap<>();
    private final AtomicInteger idSequence = new AtomicInteger(1000);

    @Override
    public String nextMatchId() {
        return "WD-" + idSequence.incrementAndGet();
    }

    @Override
    public void save(Match match) {
        matches.put(match.getId().toUpperCase(Locale.ROOT), match);
    }

    @Override
    public Optional<Match> findById(String matchId) {
        if (matchId == null || matchId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(matches.get(matchId.trim().toUpperCase(Locale.ROOT)));
    }
}
