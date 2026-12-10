package wordduel.match.state;

import wordduel.match.model.Match;
import wordduel.match.model.Player;

/**
 * Active battle state.
 * Blocks additional joins, enforces turn order, and transitions to FinishedState
 * as soon as either player drops to 0 HP.
 */
public class InProgressState implements MatchState {

    @Override
    public String getStatusName() {
        return "IN_PROGRESS";
    }

    @Override
    public void handleJoin(Match match, Player player2) {
        throw new IllegalStateException("Match is already in progress");
    }

    @Override
    public void assertCanSubmitWord(Match match, String playerName) {
        // Verifies the player actually belongs to this match
        match.getPlayerByName(playerName);

        if (!match.isPlayersTurn(playerName)) {
            throw new IllegalStateException(
                    "It is currently " + match.getCurrentTurnPlayerName() + "'s turn");
        }
    }

    @Override
    public void checkMatchCompletion(Match match) {
        if (!match.getPlayer1().isAlive()) {
            finishMatch(match, match.getPlayer2().getName());
        } else if (match.getPlayer2() != null && !match.getPlayer2().isAlive()) {
            finishMatch(match, match.getPlayer1().getName());
        }
    }

    private void finishMatch(Match match, String winnerName) {
        match.setWinnerName(winnerName);
        match.setLastActionSummary(match.getLastActionSummary() + " " + winnerName + " wins the duel!");
        match.setState(new FinishedState());
    }
}
