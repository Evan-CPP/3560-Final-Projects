package wordduel.match.state;

import org.junit.jupiter.api.Test;
import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.ScoringMode;

import static org.junit.jupiter.api.Assertions.*;

class MatchStateTest {

    @Test
    void matchStartsInWaitingStateAndBlocksWordSubmission() {
        Match match = new Match("WD-3001", new Player("Alice"), ScoringMode.WORD_LENGTH, "STR");

        assertEquals("WAITING_FOR_OPPONENT", match.getStatusName());
        assertThrows(IllegalStateException.class,
                () -> match.getState().assertCanSubmitWord(match, "Alice"));
    }

    @Test
    void joiningTransitionsMatchToInProgressAndBlocksThirdPlayer() {
        Match match = new Match("WD-3002", new Player("Alice"), ScoringMode.SCRABBLE, "ING");

        match.join(new Player("Bob"));

        assertEquals("IN_PROGRESS", match.getStatusName());
        assertThrows(IllegalStateException.class, () -> match.join(new Player("Charlie")));
    }

    @Test
    void inProgressStateEnforcesTurnOrder() {
        Match match = new Match("WD-3003", new Player("Alice"), ScoringMode.WORD_LENGTH, "ART");
        match.join(new Player("Bob"));

        assertDoesNotThrow(() -> match.getState().assertCanSubmitWord(match, "Alice"));
        assertThrows(IllegalStateException.class,
                () -> match.getState().assertCanSubmitWord(match, "Bob"));
    }

    @Test
    void droppingToZeroHpTransitionsToFinishedStateAndLocksMatch() {
        Match match = new Match("WD-3004", new Player("Alice", 10), ScoringMode.WORD_LENGTH, "EST");
        match.join(new Player("Bob", 10));

        match.getPlayer2().takeDamage(10);
        match.getState().checkMatchCompletion(match);

        assertEquals("FINISHED", match.getStatusName());
        assertEquals("Alice", match.getWinnerName());
        assertThrows(IllegalStateException.class,
                () -> match.getState().assertCanSubmitWord(match, "Alice"));
        assertThrows(IllegalStateException.class,
                () -> match.join(new Player("Charlie")));
    }
}
