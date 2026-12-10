package wordduel.match.state;

import wordduel.match.model.Match;
import wordduel.match.model.Player;

/**
 * Initial state after Player 1 creates a match.
 * Allows Player 2 to join and transitions the match to InProgressState.
 */
public class WaitingForOpponentState implements MatchState {

    @Override
    public String getStatusName() {
        return "WAITING_FOR_OPPONENT";
    }

    @Override
    public void handleJoin(Match match, Player player2) {
        match.addSecondPlayer(player2);
        match.setState(new InProgressState());
    }

    @Override
    public void assertCanSubmitWord(Match match, String playerName) {
        throw new IllegalStateException("Match is still waiting for an opponent to join");
    }

    @Override
    public void checkMatchCompletion(Match match) {
        // Match has not started yet.
    }
}
