package cardgame.state;

import cardgame.core.GameEngine;
import cardgame.io.ConsoleIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private static class CapturingConsoleIO implements ConsoleIO {
        final List<String> output = new ArrayList<>();

        @Override
        public String readLine() {
            return null;
        }

        @Override
        public void println(String message) {
            output.add(message);
        }

        @Override
        public void print(String message) {
            output.add(message);
        }

        boolean containsText(String text) {
            return output.stream().anyMatch(line -> line.contains(text));
        }
    }

    private CapturingConsoleIO io;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        io = new CapturingConsoleIO();
        engine = new GameEngine(io, new Random(42));
    }

    @Test
    void initialStateIsPlayerTurnOnFloorOne() {
        assertEquals(PlayerTurnState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(0, engine.getEncounterIndex());
        assertEquals(1, engine.getTurnNumber());
        assertEquals("Goblin Raider", engine.getCurrentEnemy().getName());
        assertEquals(5, engine.getPlayer().getDeckManager().getHand().size());
    }

    @Test
    void endTurnResolvesEnemyTurnAutomaticallyAndAdvancesToTurnTwo() {
        int hpBefore = engine.getPlayer().getHp();

        engine.processInput("end");

        assertEquals(PlayerTurnState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(2, engine.getTurnNumber());
        // Goblin Raider attacks for 6; Iron Charm gave +3 Block -> 3 HP lost
        assertEquals(hpBefore - 3, engine.getPlayer().getHp());
        assertEquals(3, engine.getPlayer().getEnergy());
        assertEquals(5, engine.getPlayer().getDeckManager().getHand().size());
    }

    @Test
    void defeatingEnemyOnFloorOneTransitionsToRewardDraftState() {
        // Reduce enemy to 1 HP so any Strike kills it, or trigger defeat directly after lethal damage
        engine.getCurrentEnemy().takeDamage(engine.getCurrentEnemy().getHp());
        engine.onEnemyDefeated();

        assertEquals(RewardDraftState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(3, engine.getRewardChoices().size());
    }

    @Test
    void rewardDraftPickAddsCardToMasterDeckAndAdvancesToFloorTwo() {
        engine.getCurrentEnemy().takeDamage(engine.getCurrentEnemy().getHp());
        engine.onEnemyDefeated();
        String chosenCardName = engine.getRewardChoices().getFirst().getName();

        engine.processInput("pick 1");

        assertEquals(PlayerTurnState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(1, engine.getEncounterIndex());
        assertEquals(1, engine.getTurnNumber());
        assertEquals("Iron Automaton", engine.getCurrentEnemy().getName());
        assertEquals(11, engine.getPlayer().getDeckManager().getMasterDeck().size());
        assertTrue(engine.getPlayer().getDeckManager().getMasterDeck().stream()
                .anyMatch(c -> c.getName().equals(chosenCardName)));
    }

    @Test
    void rewardDraftUpgradeDecoratesCardAndAdvancesEncounter() {
        engine.getCurrentEnemy().takeDamage(engine.getCurrentEnemy().getHp());
        engine.onEnemyDefeated();

        engine.processInput("upgrade 1 damage");

        assertEquals(PlayerTurnState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(1, engine.getEncounterIndex());
        assertEquals("Strike+", engine.getPlayer().getDeckManager().getMasterDeck().getFirst().getName());
        assertTrue(engine.getPlayer().getDeckManager().getMasterDeck().getFirst()
                .getDescription().contains("[+3 Damage]"));
    }

    @Test
    void rewardDraftSkipAdvancesWithoutModifyingDeck() {
        engine.getCurrentEnemy().takeDamage(engine.getCurrentEnemy().getHp());
        engine.onEnemyDefeated();

        engine.processInput("skip");

        assertEquals(PlayerTurnState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(1, engine.getEncounterIndex());
        assertEquals(10, engine.getPlayer().getDeckManager().getMasterDeck().size());
    }

    @Test
    void invalidCommandsPrintHelpfulErrorsWithoutChangingState() {
        engine.processInput("foobar");
        engine.processInput("play abc");
        engine.processInput("play 99");

        assertEquals(PlayerTurnState.STATE_NAME, engine.getCurrentState().getStateName());
        assertTrue(io.containsText("Unknown command"));
        assertTrue(io.containsText("Invalid card number"));
        assertTrue(io.containsText("Cannot play card"));
    }

    @Test
    void quitCommandStopsEngineCleanly() {
        assertTrue(engine.isRunning());

        engine.processInput("quit");

        assertFalse(engine.isRunning());
        assertTrue(io.containsText("Exiting SpireLite"));
    }
}