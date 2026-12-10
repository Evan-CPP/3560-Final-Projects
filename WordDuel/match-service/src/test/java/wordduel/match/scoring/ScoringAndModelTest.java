package wordduel.match.scoring;

import org.junit.jupiter.api.Test;
import wordduel.match.model.Match;
import wordduel.match.model.Player;
import wordduel.match.model.ScoringMode;

import static org.junit.jupiter.api.Assertions.*;

class ScoringAndModelTest {

    @Test
    void wordLengthStrategyCalculatesDamageByCharacterCount() {
        ScoringStrategy strategy = new WordLengthStrategy();

        assertEquals(ScoringMode.WORD_LENGTH, strategy.getMode());
        assertEquals(9, strategy.calculateDamage("astronaut"));
        assertEquals(5, strategy.calculateDamage("  start "));
        assertEquals(0, strategy.calculateDamage("   "));
    }

    @Test
    void scrabbleStrategyCalculatesStandardLetterValues() {
        ScoringStrategy strategy = new ScrabbleScoreStrategy();

        assertEquals(ScoringMode.SCRABBLE, strategy.getMode());
        // Q(10) + U(1) + A(1) + R(1) + T(1) + Z(10) = 24
        assertEquals(24, strategy.calculateDamage("quartz"));
        // A(1)+S(1)+T(1)+R(1)+O(1)+N(1)+A(1)+U(1)+T(1) = 9
        assertEquals(9, strategy.calculateDamage("Astronaut"));
        assertEquals(0, strategy.calculateDamage(null));
    }

    @Test
    void playerDamageClampsAtZero() {
        Player alice = new Player("Alice", 20);
        assertTrue(alice.isAlive());

        alice.takeDamage(12);
        assertEquals(8, alice.getHp());
        assertTrue(alice.isAlive());

        alice.takeDamage(50);
        assertEquals(0, alice.getHp());
        assertFalse(alice.isAlive());
    }

    @Test
    void matchTracksPlayersTurnsAndUsedWordsCaseInsensitively() {
        Match match = new Match("WD-1001", new Player("Alice"), ScoringMode.SCRABBLE, "str");
        match.addSecondPlayer(new Player("Bob"));

        assertEquals("STR", match.getCurrentSyllable());
        assertTrue(match.isPlayersTurn("Alice"));
        assertEquals("Bob", match.getOpponentOf("Alice").getName());

        match.switchTurn();
        assertTrue(match.isPlayersTurn("Bob"));

        match.recordUsedWord("Astronaut");
        assertTrue(match.hasUsedWord("astronaut"));
        assertTrue(match.hasUsedWord("ASTRONAUT"));
        assertFalse(match.hasUsedWord("string"));
    }

    @Test
    void matchRejectsDuplicatePlayerName() {
        Match match = new Match("WD-1002", new Player("Alice"), ScoringMode.WORD_LENGTH, "ing");
        assertThrows(IllegalArgumentException.class, () -> match.addSecondPlayer(new Player("alice")));
    }
}
