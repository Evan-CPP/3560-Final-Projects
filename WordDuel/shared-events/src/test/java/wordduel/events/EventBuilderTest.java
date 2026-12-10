package wordduel.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventBuilderTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void buildsWordAcceptedEventWithDefaults() {
        WordAcceptedEvent event = WordAcceptedEvent.builder()
                .matchId("WD-1001")
                .playerName("Alice")
                .word("astronaut")
                .syllablePrompt("STR")
                .damageDealt(12)
                .scoringMode("SCRABBLE")
                .build();

        assertEquals("WD-1001", event.getMatchId());
        assertEquals("Alice", event.getPlayerName());
        assertEquals("astronaut", event.getWord());
        assertEquals("STR", event.getSyllablePrompt());
        assertEquals(12, event.getDamageDealt());
        assertEquals("SCRABBLE", event.getScoringMode());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void wordAcceptedEventRejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> WordAcceptedEvent.builder()
                .matchId("WD-1001")
                .playerName("Alice")
                .word("")
                .syllablePrompt("STR")
                .damageDealt(10)
                .scoringMode("WORD_LENGTH")
                .build());

        assertThrows(IllegalArgumentException.class, () -> WordAcceptedEvent.builder()
                .matchId("WD-1001")
                .playerName("Alice")
                .word("astronaut")
                .syllablePrompt("STR")
                .damageDealt(-3)
                .scoringMode("WORD_LENGTH")
                .build());
    }

    @Test
    void wordAcceptedEventRoundTripsThroughJson() throws Exception {
        WordAcceptedEvent original = WordAcceptedEvent.builder()
                .matchId("WD-1001")
                .playerName("Alice")
                .word("astronaut")
                .syllablePrompt("STR")
                .damageDealt(12)
                .scoringMode("SCRABBLE")
                .timestamp("2026-12-10T20:00:00Z")
                .build();

        String json = objectMapper.writeValueAsString(original);
        WordAcceptedEvent restored = objectMapper.readValue(json, WordAcceptedEvent.class);

        assertEquals(original.getMatchId(), restored.getMatchId());
        assertEquals(original.getPlayerName(), restored.getPlayerName());
        assertEquals(original.getWord(), restored.getWord());
        assertEquals(original.getDamageDealt(), restored.getDamageDealt());
        assertEquals(original.getTimestamp(), restored.getTimestamp());
    }

    @Test
    void buildsMatchFinishedEventWithDefaults() {
        MatchFinishedEvent event = MatchFinishedEvent.builder()
                .matchId("WD-1001")
                .winnerName("Alice")
                .loserName("Bob")
                .totalTurns(9)
                .scoringMode("WORD_LENGTH")
                .build();

        assertEquals("WD-1001", event.getMatchId());
        assertEquals("Alice", event.getWinnerName());
        assertEquals("Bob", event.getLoserName());
        assertEquals(9, event.getTotalTurns());
        assertEquals("WORD_LENGTH", event.getScoringMode());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void matchFinishedEventRejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> MatchFinishedEvent.builder()
                .matchId("WD-1001")
                .winnerName("Alice")
                .loserName(" ")
                .totalTurns(5)
                .scoringMode("SCRABBLE")
                .build());

        assertThrows(IllegalArgumentException.class, () -> MatchFinishedEvent.builder()
                .matchId("WD-1001")
                .winnerName("Alice")
                .loserName("Bob")
                .totalTurns(-1)
                .scoringMode("SCRABBLE")
                .build());
    }

    @Test
    void matchFinishedEventRoundTripsThroughJson() throws Exception {
        MatchFinishedEvent original = MatchFinishedEvent.builder()
                .matchId("WD-2002")
                .winnerName("Bob")
                .loserName("Alice")
                .totalTurns(11)
                .scoringMode("SCRABBLE")
                .timestamp("2026-12-10T20:15:00Z")
                .build();

        String json = objectMapper.writeValueAsString(original);
        MatchFinishedEvent restored = objectMapper.readValue(json, MatchFinishedEvent.class);

        assertEquals(original.getMatchId(), restored.getMatchId());
        assertEquals(original.getWinnerName(), restored.getWinnerName());
        assertEquals(original.getLoserName(), restored.getLoserName());
        assertEquals(original.getTotalTurns(), restored.getTotalTurns());
        assertEquals(original.getTimestamp(), restored.getTimestamp());
    }
}
