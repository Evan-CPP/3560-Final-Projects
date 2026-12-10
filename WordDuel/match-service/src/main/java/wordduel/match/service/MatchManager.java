package wordduel.match.service;

import org.springframework.stereotype.Service;
import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.ScoringMode;
import wordduel.match.model.TurnResult;
import wordduel.match.repository.MatchRepository;

import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Coordinates match creation, joining, lookup, and turn execution.
 * Storage is delegated to MatchRepository for clean separation of concerns.
 */
@Service
public class MatchManager {

    private final MatchRepository matchRepository;
    private final SyllableProvider syllableProvider;
    private final TurnProcessor turnProcessor;

    public MatchManager(
            MatchRepository matchRepository,
            SyllableProvider syllableProvider,
            TurnProcessor turnProcessor) {
        this.matchRepository = matchRepository;
        this.syllableProvider = syllableProvider;
        this.turnProcessor = turnProcessor;
    }

    public Match createMatch(String player1Name, ScoringMode scoringMode) {
        ScoringMode mode = scoringMode != null ? scoringMode : ScoringMode.WORD_LENGTH;
        String matchId = matchRepository.nextMatchId();
        String initialSyllable = syllableProvider.nextSyllable(null);

        Match match = new Match(matchId, new Player(player1Name), mode, initialSyllable);
        matchRepository.save(match);
        return match;
    }

    public Match joinMatch(String matchId, String player2Name) {
        Match match = getMatch(matchId);
        synchronized (match) {
            match.join(new Player(player2Name));
            matchRepository.save(match);
            return match;
        }
    }

    public Match getMatch(String matchId) {
        if (matchId == null || matchId.isBlank()) {
            throw new IllegalArgumentException("Match ID is required");
        }
        String normalizedId = matchId.trim().toUpperCase(Locale.ROOT);
        return matchRepository.findById(normalizedId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + normalizedId));
    }

    public TurnResult submitWord(String matchId, String playerName, String word) {
        Match match = getMatch(matchId);
        synchronized (match) {
            TurnResult result = turnProcessor.processTurn(match, playerName, word);
            matchRepository.save(match);
            return result;
        }
    }
}
