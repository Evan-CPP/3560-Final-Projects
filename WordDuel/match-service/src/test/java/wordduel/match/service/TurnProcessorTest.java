package wordduel.match.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.WordAcceptedEvent;
import wordduel.match.dictionary.DictionaryClient;
import wordduel.match.messaging.MatchEventPublisher;
import wordduel.match.model.DictionaryWord;
import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.ScoringMode;
import wordduel.match.model.TurnResult;
import wordduel.match.scoring.ScrabbleScoreStrategy;
import wordduel.match.scoring.WordLengthStrategy;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TurnProcessorTest {

    private DictionaryClient dictionaryClient;
    private MatchEventPublisher eventPublisher;
    private StandardTurnProcessor turnProcessor;

    @BeforeEach
    void setUp() {
        dictionaryClient = mock(DictionaryClient.class);
        eventPublisher = mock(MatchEventPublisher.class);
        turnProcessor = new StandardTurnProcessor(
                dictionaryClient,
                List.of(new WordLengthStrategy(), new ScrabbleScoreStrategy()),
                new SyllableProvider(),
                eventPublisher
        );
    }

    @Test
    void validWordDealsDamageSwitchesTurnAndPublishesWordAcceptedEvent() {
        Match match = new Match("WD-5001", new Player("Alice", 50), ScoringMode.WORD_LENGTH, "STR");
        match.join(new Player("Bob", 50));

        when(dictionaryClient.lookup("astronaut"))
                .thenReturn(Optional.of(new DictionaryWord("astronaut", "noun", "A space traveler.")));

        TurnResult result = turnProcessor.processTurn(match, "Alice", "Astronaut");

        assertTrue(result.accepted());
        assertEquals(9, result.damageDealt());
        assertEquals(0, result.selfPenalty());
        assertFalse(result.matchFinished());
        assertEquals(41, match.getPlayer2().getHp());
        assertTrue(match.isPlayersTurn("Bob"));
        assertNotEquals("STR", match.getCurrentSyllable());

        ArgumentCaptor<WordAcceptedEvent> captor = ArgumentCaptor.forClass(WordAcceptedEvent.class);
        verify(eventPublisher).publishWordAccepted(captor.capture());
        assertEquals("astronaut", captor.getValue().getWord());
        assertEquals("STR", captor.getValue().getSyllablePrompt());
        assertEquals(9, captor.getValue().getDamageDealt());
        verify(eventPublisher, never()).publishMatchFinished(any());
    }

    @Test
    void invalidWordAppliesSelfPenaltyAndSkipsWordAcceptedEvent() {
        Match match = new Match("WD-5002", new Player("Alice", 50), ScoringMode.SCRABBLE, "STR");
        match.join(new Player("Bob", 50));

        TurnResult result = turnProcessor.processTurn(match, "Alice", "apple");

        assertFalse(result.accepted());
        assertEquals(0, result.damageDealt());
        assertEquals(TurnProcessor.INVALID_WORD_PENALTY, result.selfPenalty());
        assertEquals(45, match.getPlayer1().getHp());
        assertEquals(50, match.getPlayer2().getHp());
        assertTrue(match.isPlayersTurn("Bob"));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void lethalValidWordFinishesMatchAndPublishesBothEvents() {
        Match match = new Match("WD-5003", new Player("Alice", 50), ScoringMode.WORD_LENGTH, "STR");
        match.join(new Player("Bob", 8));

        when(dictionaryClient.lookup("astronaut"))
                .thenReturn(Optional.of(new DictionaryWord("astronaut", "noun", "A space traveler.")));

        TurnResult result = turnProcessor.processTurn(match, "Alice", "astronaut");

        assertTrue(result.accepted());
        assertTrue(result.matchFinished());
        assertEquals("Alice", result.winnerName());
        assertEquals("FINISHED", match.getStatusName());
        assertEquals(0, match.getPlayer2().getHp());

        verify(eventPublisher).publishWordAccepted(any(WordAcceptedEvent.class));
        ArgumentCaptor<MatchFinishedEvent> finishedCaptor = ArgumentCaptor.forClass(MatchFinishedEvent.class);
        verify(eventPublisher).publishMatchFinished(finishedCaptor.capture());
        assertEquals("Alice", finishedCaptor.getValue().getWinnerName());
        assertEquals("Bob", finishedCaptor.getValue().getLoserName());
        assertEquals(1, finishedCaptor.getValue().getTotalTurns());
    }

    @Test
    void lethalSelfPenaltyFinishesMatchAndPublishesOnlyMatchFinishedEvent() {
        Match match = new Match("WD-5004", new Player("Alice", 5), ScoringMode.WORD_LENGTH, "STR");
        match.join(new Player("Bob", 50));

        TurnResult result = turnProcessor.processTurn(match, "Alice", "apple");

        assertFalse(result.accepted());
        assertTrue(result.matchFinished());
        assertEquals("Bob", result.winnerName());
        assertEquals(0, match.getPlayer1().getHp());

        verify(eventPublisher, never()).publishWordAccepted(any());
        verify(eventPublisher).publishMatchFinished(any(MatchFinishedEvent.class));
    }

    @Test
    void outOfTurnSubmissionThrowsWithoutPublishingEvents() {
        Match match = new Match("WD-5005", new Player("Alice", 50), ScoringMode.WORD_LENGTH, "STR");
        match.join(new Player("Bob", 50));

        assertThrows(IllegalStateException.class,
                () -> turnProcessor.processTurn(match, "Bob", "astronaut"));
        verifyNoInteractions(eventPublisher);
    }
}
