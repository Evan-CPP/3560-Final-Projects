package wordduel.match.repository;

import wordduel.match.model.Match;

import java.util.Optional;

/**
 * Persistence contract for Match aggregates, decoupling storage from MatchManager.
 */
public interface MatchRepository {

    String nextMatchId();

    void save(Match match);

    Optional<Match> findById(String matchId);
}
