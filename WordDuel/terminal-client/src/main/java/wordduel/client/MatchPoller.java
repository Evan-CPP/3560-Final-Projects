package wordduel.client;

import wordduel.client.dto.ClientDtos.MatchView;
import wordduel.client.facade.WordDuelFacade;

/**
 * Encapsulates HTTP polling loops for waiting on an opponent to join or finish their turn.
 */
public class MatchPoller {

    private static final long POLL_INTERVAL_MS = 1500;

    private final WordDuelFacade facade;

    public MatchPoller(WordDuelFacade facade) {
        this.facade = facade;
    }

    public MatchView waitForOpponentToJoin(MatchView initialMatch) {
        MatchView current = initialMatch;
        while ("WAITING_FOR_OPPONENT".equals(current.status())) {
            sleepQuietly();
            current = facade.getMatch(current.id());
        }
        return current;
    }

    public MatchView waitForPlayersTurn(MatchView currentMatch, String playerName) {
        MatchView current = currentMatch;
        while (!"FINISHED".equals(current.status())
                && !playerName.equalsIgnoreCase(current.currentTurnPlayerName())) {
            sleepQuietly();
            current = facade.getMatch(current.id());
        }
        return current;
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(POLL_INTERVAL_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
