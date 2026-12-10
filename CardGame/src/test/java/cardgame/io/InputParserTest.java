package cardgame.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputParserTest {

    private InputParser parser;

    @BeforeEach
    void setUp() {
        parser = new InputParser();
    }

    @Test
    void parsesSimpleAndGlobalCommandsCaseInsensitively() {
        assertEquals(CommandType.END, parser.parse("  END  ").type());
        assertEquals(CommandType.UNDO, parser.parse("Undo").type());
        assertEquals(CommandType.SKIP, parser.parse("skip").type());

        ParsedCommand deck = parser.parse("DECK");
        assertEquals(CommandType.DECK, deck.type());
        assertTrue(deck.isGlobal());
        assertTrue(parser.parse("save").isGlobal());
        assertTrue(parser.parse("load").isGlobal());
        assertTrue(parser.parse("help").isGlobal());
        assertTrue(parser.parse("quit").isGlobal());
        assertFalse(parser.parse("end").isGlobal());
    }

    @Test
    void parsesPlayCommandAndHandlesMissingOrInvalidCardNumber() {
        ParsedCommand valid = parser.parse("  play   2 ");
        assertEquals(CommandType.PLAY, valid.type());
        assertEquals(2, valid.primaryIndex());
        assertNull(valid.errorMessage());

        ParsedCommand missing = parser.parse("play");
        assertEquals(CommandType.INVALID, missing.type());
        assertTrue(missing.errorMessage().contains("Usage: play"));

        ParsedCommand nonNumeric = parser.parse("play abc");
        assertEquals(CommandType.INVALID, nonNumeric.type());
        assertTrue(nonNumeric.errorMessage().contains("Invalid card number"));
    }

    @Test
    void parsesPickCommandAndHandlesMissingOrInvalidChoiceNumber() {
        ParsedCommand valid = parser.parse("pick 3");
        assertEquals(CommandType.PICK, valid.type());
        assertEquals(3, valid.primaryIndex());

        ParsedCommand missing = parser.parse("pick");
        assertEquals(CommandType.INVALID, missing.type());
        assertTrue(missing.errorMessage().contains("Usage: pick"));

        ParsedCommand bad = parser.parse("pick xyz");
        assertEquals(CommandType.INVALID, bad.type());
        assertTrue(bad.errorMessage().contains("Invalid choice number"));
    }

    @Test
    void parsesUpgradeCommandAndNormalizesUpgradeType() {
        ParsedCommand valid = parser.parse("upgrade 4 DAMAGE");
        assertEquals(CommandType.UPGRADE, valid.type());
        assertEquals(4, valid.primaryIndex());
        assertEquals("damage", valid.secondaryArg());

        ParsedCommand incomplete = parser.parse("upgrade 4");
        assertEquals(CommandType.INVALID, incomplete.type());
        assertTrue(incomplete.errorMessage().contains("Usage: upgrade"));

        ParsedCommand badIndex = parser.parse("upgrade two block");
        assertEquals(CommandType.INVALID, badIndex.type());
        assertTrue(badIndex.errorMessage().contains("Invalid deck card number"));
    }

    @Test
    void blankOrNullInputReturnsEmptyCommand() {
        assertEquals(CommandType.EMPTY, parser.parse(null).type());
        assertEquals(CommandType.EMPTY, parser.parse("").type());
        assertEquals(CommandType.EMPTY, parser.parse("    ").type());
    }

    @Test
    void unrecognizedVerbReturnsUnknownCommandWithHelpfulMessage() {
        ParsedCommand unknown = parser.parse("foobar 123");

        assertEquals(CommandType.UNKNOWN, unknown.type());
        assertEquals("foobar", unknown.rawVerb());
        assertTrue(unknown.errorMessage().contains("Unknown command"));
    }
}