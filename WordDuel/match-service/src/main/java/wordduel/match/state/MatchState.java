package wordduel.match.state;

import wordduel.match.model.Match;
import wordduel.match.model.Player;

/**
 * STATE PATTERN:
 * Encapsulates behavior and allowed transitions for each phase of a Match's lifecycle.
 */
public interface MatchState {

    String getStatusName();

    void handleJoin(Match match, Player player2);

    void assertCanSubmitWord(Match match, String playerName);

    void checkMatchCompletion(Match match);
}
