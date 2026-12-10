package wordduel.match.state;

import wordduel.match.model.Match;
import wordduel.match.model.Player;

/**
 * Terminal state once a winner is crowned.
 * Rejects any further joins or word submissions.
 */
public class FinishedState implements MatchState {

    @Override
    public String getStatusName() {
        return "FINISHED";
    }

    @Override
    public void handleJoin(Match match, Player player2) {
        throw new IllegalStateException("Match has already finished");
    }

    @Override
    public void assertCanSubmitWord(Match match, String playerName) {
        throw new IllegalStateException("Match has already finished. Winner: " + match.getWinnerName());
    }

    @Override
    public void checkMatchCompletion(Match match) {
        // Already finished.
    }
}
