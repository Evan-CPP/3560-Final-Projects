package cardgame.state;

import cardgame.core.GameEngine;
import cardgame.io.ConsoleIO;
import cardgame.io.ParsedCommand;

public class GameOverState implements GameState {
    public static final String STATE_NAME = "GAME_OVER";

    private final boolean victory;

    public GameOverState(boolean victory) {
        this.victory = victory;
    }

    public boolean isVictory() {
        return victory;
    }

    @Override
    public String getStateName() {
        return STATE_NAME;
    }

    @Override
    public boolean requiresInput() {
        return false;
    }

    @Override
    public void render(GameEngine engine) {
        // Rendered upon handling game over below.
    }

    @Override
    public void handleCommand(GameEngine engine, ParsedCommand command) {
        ConsoleIO io = engine.getIo();
        io.println();
        io.println("============================================================");
        if (victory) {
            io.println("VICTORY! You conquered all " + engine.getTotalEncounters() + " floors of SpireLite!");
        } else {
            io.println("DEFEAT! You fell on Floor " + (engine.getEncounterIndex() + 1) + ".");
        }
        io.println("Final HP: " + engine.getPlayer().getHp() + "/" + engine.getPlayer().getMaxHp());
        io.println(engine.getStatsTracker().formatSummary());
        io.println("============================================================");
        engine.stop();
    }
}