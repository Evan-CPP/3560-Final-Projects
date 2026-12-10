package cardgame;

import cardgame.core.GameEngine;
import cardgame.io.StandardConsoleIO;

public class Main {
    public static void main(String[] args) {
        GameEngine engine = new GameEngine(new StandardConsoleIO());
        engine.run();
    }
}