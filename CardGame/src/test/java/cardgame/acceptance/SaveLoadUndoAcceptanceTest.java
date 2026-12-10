package cardgame.acceptance;

import cardgame.core.GameEngine;
import cardgame.io.ConsoleIO;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SaveLoadUndoAcceptanceTest {

    private static class ScriptedConsoleIO implements ConsoleIO {
        private final Queue<String> commands;
        private final List<String> output = new ArrayList<>();

        ScriptedConsoleIO(List<String> commands) {
            this.commands = new ArrayDeque<>(commands);
        }

        @Override
        public String readLine() {
            return commands.poll();
        }

        @Override
        public void println(String message) {
            output.add(message);
        }

        @Override
        public void print(String message) {
            output.add(message);
        }

        String transcript() {
            return String.join("\n", output);
        }
    }

    @Test
    void undoRevertsPlayedCardAndSaveLoadRestoresCheckpointAcrossTurns() {
        ScriptedConsoleIO io = new ScriptedConsoleIO(List.of(
                "help",
                "deck",
                "save",        // Checkpoint at Floor 1, Turn 1 (full HP, full enemy HP, 3 energy)
                "play 1",      // Play first card in hand
                "undo",        // Undo card play -> restores energy, hand, enemy HP
                "play 1",      // Replay card 1
                "end",         // End Turn 1 -> Goblin Raider acts, advances to Turn 2
                "undo",        // Should report nothing to undo on Turn 2
                "load",        // Restore Floor 1, Turn 1 checkpoint!
                "quit"
        ));

        GameEngine engine = new GameEngine(io, new Random(7));
        engine.run();

        String transcript = io.transcript();
        assertFalse(engine.isRunning());
        assertEquals(1, engine.getTurnNumber());
        assertEquals(GameEngine.DEFAULT_PLAYER_HP, engine.getPlayer().getHp());
        assertEquals(3, engine.getPlayer().getEnergy());
        assertEquals(28, engine.getCurrentEnemy().getHp());
        assertEquals(0, engine.getStatsTracker().getCardsPlayed());
        assertTrue(transcript.contains("SpireLite Commands"));
        assertTrue(transcript.contains("Master Deck (10 cards)"));
        assertTrue(transcript.contains("Saved checkpoint:"));
        assertTrue(transcript.contains("Undid: Play"));
        assertTrue(transcript.contains("Nothing to undo this turn."));
        assertTrue(transcript.contains("Loaded checkpoint:"));
    }

    @Test
    void loadWithoutPriorSavePrintsGracefulWarning() {
        ScriptedConsoleIO io = new ScriptedConsoleIO(List.of("load", "quit"));
        GameEngine engine = new GameEngine(io, new Random(7));

        engine.run();

        assertTrue(io.transcript().contains("No saved checkpoint available"));
    }
}