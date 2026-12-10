package cardgame.acceptance;

import cardgame.core.GameEngine;
import cardgame.io.ConsoleIO;
import cardgame.state.GameOverState;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class FullRunAcceptanceTest {

    /**
     * Black-box ConsoleIO driver that reads only rendered terminal text
     * and issues standard player commands to complete a full 3-floor tower run.
     */
    private static class TacticalTerminalPlayerIO implements ConsoleIO {
        private static final Pattern ENERGY_PATTERN = Pattern.compile("Energy:\\s*(\\d+)/(\\d+)");
        private static final Pattern BLOCK_PATTERN = Pattern.compile("PLAYER:.*Block:\\s*(\\d+)");
        private static final Pattern INTENT_ATTACK_PATTERN = Pattern.compile("INTENT:.*Attack for\\s*(\\d+)");
        private static final Pattern HAND_CARD_PATTERN = Pattern.compile("^\\s*(\\d+)\\.\\s+(.+?)\\s+\\(Cost\\s*(\\d+)\\)\\s*-\\s*(.+)$");

        private final List<String> fullTranscript = new ArrayList<>();
        private final List<String> currentScreen = new ArrayList<>();
        private int rewardsHandled = 0;
        private int commandCount = 0;

        @Override
        public void println(String message) {
            fullTranscript.add(message);
            currentScreen.add(message);
        }

        @Override
        public void print(String message) {
            fullTranscript.add(message);
        }

        @Override
        public String readLine() {
            commandCount++;
            if (commandCount > 250) {
                return "quit";
            }

            List<String> screen = new ArrayList<>(currentScreen);
            currentScreen.clear();

            boolean isRewardScreen = screen.stream().anyMatch(l -> l.contains("REWARD DRAFT"));
            if (isRewardScreen) {
                rewardsHandled++;
                if (rewardsHandled == 1) {
                    return "pick 1";
                }
                if (rewardsHandled == 2) {
                    return "upgrade 1 damage";
                }
                return "skip";
            }

            int energy = 0;
            int playerBlock = 0;
            int incomingDamage = 0;
            record HandEntry(int number, String name, int cost, String description) {}
            List<HandEntry> hand = new ArrayList<>();

            for (String line : screen) {
                Matcher em = ENERGY_PATTERN.matcher(line);
                if (em.find()) {
                    energy = Integer.parseInt(em.group(1));
                }
                Matcher bm = BLOCK_PATTERN.matcher(line);
                if (bm.find()) {
                    playerBlock = Integer.parseInt(bm.group(1));
                }
                Matcher im = INTENT_ATTACK_PATTERN.matcher(line);
                if (im.find()) {
                    incomingDamage = Integer.parseInt(im.group(1));
                }
                Matcher hm = HAND_CARD_PATTERN.matcher(line);
                if (hm.matches()) {
                    hand.add(new HandEntry(
                            Integer.parseInt(hm.group(1)),
                            hm.group(2),
                            Integer.parseInt(hm.group(3)),
                            hm.group(4)
                    ));
                }
            }

            // Defend if enemy is attacking and we have less block than incoming damage
            if (incomingDamage > 0 && playerBlock < incomingDamage) {
                for (HandEntry card : hand) {
                    if (card.cost() <= energy && card.description().contains("Block")) {
                        return "play " + card.number();
                    }
                }
            }

            // Otherwise play any affordable offensive/utility card
            for (HandEntry card : hand) {
                if (card.cost() <= energy && card.description().contains("damage")) {
                    return "play " + card.number();
                }
            }

            return "end";
        }

        String transcriptText() {
            return String.join("\n", fullTranscript);
        }
    }

    private static class QueueConsoleIO implements ConsoleIO {
        private final Queue<String> inputs;
        private final List<String> output = new ArrayList<>();

        QueueConsoleIO(List<String> commands) {
            this.inputs = new ArrayDeque<>(commands);
        }

        @Override
        public String readLine() {
            return inputs.poll();
        }

        @Override
        public void println(String message) {
            output.add(message);
        }

        @Override
        public void print(String message) {
            output.add(message);
        }

        String transcriptText() {
            return String.join("\n", output);
        }
    }

    @Test
    void fullThreeFloorTowerRunEndsInVictoryWithDraftAndUpgrade() {
        TacticalTerminalPlayerIO io = new TacticalTerminalPlayerIO();
        GameEngine engine = new GameEngine(io, new Random(42));

        engine.run();

        String transcript = io.transcriptText();
        assertFalse(engine.isRunning());
        assertTrue(engine.isVictory(), "Expected player to win full tower run:\n" + transcript);
        assertEquals(GameOverState.STATE_NAME, engine.getCurrentState().getStateName());
        assertEquals(3, engine.getStatsTracker().getEnemiesDefeated());
        assertTrue(engine.getStatsTracker().getCardsPlayed() > 0);
        assertTrue(engine.getStatsTracker().getTotalDamageDealt() >= 116); // 28 + 38 + 50
        assertEquals(11, engine.getPlayer().getDeckManager().getMasterDeck().size());
        assertTrue(engine.getPlayer().getDeckManager().getMasterDeck().stream()
                .anyMatch(c -> c.getName().endsWith("+")));
        assertTrue(transcript.contains("Goblin Raider"));
        assertTrue(transcript.contains("Iron Automaton"));
        assertTrue(transcript.contains("Ashen Drake"));
        assertTrue(transcript.contains("VICTORY!"));
        assertTrue(transcript.contains("Run Stats ->"));
    }

    @Test
    void passivePlayerLosesToFirstEnemyAndTransitionsToDefeat() {
        List<String> commands = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            commands.add("end");
        }
        QueueConsoleIO io = new QueueConsoleIO(commands);
        GameEngine engine = new GameEngine(io, new Random(15));

        engine.run();

        String transcript = io.transcriptText();
        assertFalse(engine.isRunning());
        assertFalse(engine.isVictory());
        assertFalse(engine.getPlayer().isAlive());
        assertEquals(GameOverState.STATE_NAME, engine.getCurrentState().getStateName());
        assertTrue(transcript.contains("DEFEAT!"));
        assertTrue(transcript.contains("Iron Charm"));
        assertTrue(transcript.contains("Run Stats ->"));
    }
}