package wordduel.stats.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.WordAcceptedEvent;
import wordduel.stats.api.PlayerStatsSummary;
import wordduel.stats.model.HallOfFameWord;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StatsTrackerTest {

    private StatsTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new StatsTracker();
    }

    @Test
    void recordsWordsAndCalculatesAverageLengthAndDamage() {
        tracker.recordWordAccepted(WordAcceptedEvent.builder()
                .matchId("WD-1001")
                .playerName("Alice")
                .word("astronaut")
                .syllablePrompt("STR")
                .damageDealt(9)
                .scoringMode("WORD_LENGTH")
                .build());

        tracker.recordWordAccepted(WordAcceptedEvent.builder()
                .matchId("WD-1001")
                .playerName("alice")
                .word("start")
                .syllablePrompt("STA")
                .damageDealt(5)
                .scoringMode("WORD_LENGTH")
                .build());

        PlayerStatsSummary alice = tracker.getPlayerStats("ALICE");
        assertEquals("Alice", alice.getPlayerName());
        assertEquals(2, alice.getTotalWordsPlayed());
        assertEquals(7.0, alice.getAverageWordLength());
        assertEquals(14, alice.getTotalDamageDealt());
    }

    @Test
    void tracksWinLossRecordsStreaksAndLeaderboardOrder() {
        tracker.recordMatchFinished(MatchFinishedEvent.builder()
                .matchId("WD-1001").winnerName("Alice").loserName("Bob")
                .totalTurns(6).scoringMode("SCRABBLE").build());
        tracker.recordMatchFinished(MatchFinishedEvent.builder()
                .matchId("WD-1002").winnerName("Alice").loserName("Bob")
                .totalTurns(8).scoringMode("SCRABBLE").build());
        tracker.recordMatchFinished(MatchFinishedEvent.builder()
                .matchId("WD-1003").winnerName("Bob").loserName("Alice")
                .totalTurns(5).scoringMode("SCRABBLE").build());

        List<PlayerStatsSummary> leaderboard = tracker.getLeaderboard();
        assertEquals(2, leaderboard.size());
        assertEquals("Alice", leaderboard.get(0).getPlayerName());
        assertEquals(2, leaderboard.get(0).getWins());
        assertEquals(1, leaderboard.get(0).getLosses());
        assertEquals(0, leaderboard.get(0).getCurrentStreak());
        assertEquals(2, leaderboard.get(0).getBestStreak());

        assertEquals("Bob", leaderboard.get(1).getPlayerName());
        assertEquals(1, leaderboard.get(1).getWins());
        assertEquals(1, leaderboard.get(1).getCurrentStreak());
    }

    @Test
    void hallOfFameRanksByDamageThenWordLengthAndRespectsLimit() {
        tracker.recordWordAccepted(WordAcceptedEvent.builder()
                .matchId("WD-1001").playerName("Alice").word("start")
                .syllablePrompt("STA").damageDealt(5).scoringMode("WORD_LENGTH").build());
        tracker.recordWordAccepted(WordAcceptedEvent.builder()
                .matchId("WD-1001").playerName("Bob").word("quartz")
                .syllablePrompt("ART").damageDealt(24).scoringMode("SCRABBLE").build());
        tracker.recordWordAccepted(WordAcceptedEvent.builder()
                .matchId("WD-1002").playerName("Alice").word("astronaut")
                .syllablePrompt("STR").damageDealt(9).scoringMode("WORD_LENGTH").build());

        List<HallOfFameWord> topTwo = tracker.getHallOfFame(2);
        assertEquals(2, topTwo.size());
        assertEquals("quartz", topTwo.get(0).word());
        assertEquals("astronaut", topTwo.get(1).word());
    }

    @Test
    void unknownPlayerThrowsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> tracker.getPlayerStats("Nobody"));
    }
}
