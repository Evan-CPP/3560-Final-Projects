package cardgame.state;

import cardgame.core.GameEngine;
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
        engine.getRenderer().renderGameOver(
                victory,
                engine.getEncounterIndex(),
                engine.getTotalEncounters(),
                engine.getPlayer(),
                engine.getStatsTracker()
        );
        engine.stop();
    }
}