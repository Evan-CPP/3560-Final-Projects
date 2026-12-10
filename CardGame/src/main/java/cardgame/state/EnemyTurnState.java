package cardgame.state;

import cardgame.core.Enemy;
import cardgame.core.GameEngine;
import cardgame.core.Player;
import cardgame.event.GameEvent;
import cardgame.io.ConsoleIO;
import cardgame.io.ParsedCommand;

public class EnemyTurnState implements GameState {
    public static final String STATE_NAME = "ENEMY_TURN";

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
        // Automatic state: enemy turn actions print during handleCommand.
    }

    @Override
    public void handleCommand(GameEngine engine, ParsedCommand command) {
        ConsoleIO io = engine.getIo();
        Player player = engine.getPlayer();
        Enemy enemy = engine.getCurrentEnemy();

        if (enemy == null || !enemy.isAlive()) {
            engine.onEnemyDefeated();
            return;
        }

        enemy.clearBlock();
        io.println();
        io.println("--- Enemy Turn: " + enemy.getName() + " ---");
        io.println(enemy.getName() + " executes: " + enemy.getCurrentIntent().describe());

        int hpLost = enemy.executeIntent(player);
        if (hpLost > 0) {
            engine.getEventBus().publish(GameEvent.damageDealt(enemy, player, hpLost));
        } else if (enemy.getCurrentIntent().damage() > 0) {
            io.println(player.getName() + " blocked all incoming damage!");
        }

        enemy.tickStatuses();

        if (!player.isAlive()) {
            engine.setVictory(false);
            engine.setState(new GameOverState(false));
            return;
        }

        enemy.advanceIntent();
        engine.incrementTurnNumber();
        player.startTurn();
        engine.setState(new PlayerTurnState());
    }
}