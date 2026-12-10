package cardgame.state;

import cardgame.core.GameEngine;

public interface GameState {
    String getStateName();

    boolean requiresInput();

    void render(GameEngine engine);

    void handleInput(GameEngine engine, String rawInput);
}