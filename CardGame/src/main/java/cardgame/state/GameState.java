package cardgame.state;

import cardgame.core.GameEngine;
import cardgame.io.ParsedCommand;

public interface GameState {
    String getStateName();

    boolean requiresInput();

    void render(GameEngine engine);

    void handleCommand(GameEngine engine, ParsedCommand command);
}