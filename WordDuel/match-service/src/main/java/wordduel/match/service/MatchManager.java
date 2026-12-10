package wordduel.match.service;

import org.springframework.stereotype.Service;
import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.ScoringMode;
import wordduel.match.model.TurnResult;

import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates match creation, joining, lookup, and turn execution.
 */
@Service
public class MatchManager {

    private final Map<String, Match> matches = new ConcurrentHashMap<>();
    private final AtomicInteger idSequence = new AtomicInteger(1000);

    private final SyllableProvider syllableProvider;
    private final TurnProcessor turnProcessor;

    public MatchManager(SyllableProvider syllableProvider, TurnProcessor turnProcessor) {
        this.syllableProvider = syllableProvider;
        this.turnProcessor = turnProcessor;
    }

    public Match createMatch(String player1Name, ScoringMode scoringMode) {
        ScoringMode mode = scoringMode != null ? scoringMode : ScoringMode.WORD_LENGTH;
        String matchId = "WD-" + idSequence.incrementAndGet();
        String initialSyllable = syllableProvider.nextSyllable(null);

        Match match = new Match(matchId, new Player(player1Name), mode, initialSyllable);
        matches.put(matchId, match);
        return match;
    }

    public Match joinMatch(String matchId, String player2Name) {
        Match match = getMatch(matchId);
        synchronized (match) {
            match.join(new Player(player2Name));
            return match;
        }
    }

    public Match getMatch(String matchId) {
        if (matchId == null || matchId.isBlank()) {
            throw new IllegalArgumentException("Match ID is required");
        }
        String normalizedId = matchId.trim().toUpperCase(Locale.ROOT);
        Match match = matches.get(normalizedId);
        if (match == null) {
            throw new NoSuchElementException("Match not found: " + normalizedId);
        }
        return match;
    }

    public TurnResult submitWord(String matchId, String playerName, String word) {
        Match match = getMatch(matchId);
        synchronized (match) {
            return turnProcessor.processTurn(match, playerName, word);
        }
    }
}
