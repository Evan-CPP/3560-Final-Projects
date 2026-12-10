package cardgame.event;

import cardgame.card.Card;
import cardgame.core.Combatant;
import cardgame.core.Player;

public record GameEvent(
        GameEventType type,
        Player player,
        Combatant source,
        Combatant target,
        Card card,
        int amount,
        String message
) {
    public GameEvent {
        if (type == null) {
            throw new IllegalArgumentException("Event type must not be null.");
        }
    }

    public static GameEvent cardPlayed(Player player, Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card must not be null.");
        }
        String text = "Played " + card.getName() + " (Cost " + card.getCost() + ").";
        return new GameEvent(GameEventType.CARD_PLAYED, player, player, null, card, card.getCost(), text);
    }

    public static GameEvent damageDealt(Combatant source, Combatant target, int hpLost) {
        String sourceName = (source != null) ? source.getName() : "Unknown";
        String targetName = (target != null) ? target.getName() : "Unknown";
        String text = sourceName + " dealt " + hpLost + " HP damage to " + targetName + ".";
        Player player = (source instanceof Player p) ? p : (target instanceof Player p ? p : null);
        return new GameEvent(GameEventType.DAMAGE_DEALT, player, source, target, null, Math.max(0, hpLost), text);
    }

    public static GameEvent turnEnded(Player player, int turnNumber) {
        String text = "Ended turn " + turnNumber + ".";
        return new GameEvent(GameEventType.TURN_ENDED, player, player, null, null, turnNumber, text);
    }

    public static GameEvent enemyDefeated(Player player, Combatant enemy) {
        String enemyName = (enemy != null) ? enemy.getName() : "Enemy";
        String text = enemyName + " was defeated!";
        return new GameEvent(GameEventType.ENEMY_DEFEATED, player, player, enemy, null, 0, text);
    }

    public static GameEvent relicTriggered(Player player, String relicName, String effectDescription) {
        String text = "[" + relicName + "] " + effectDescription;
        return new GameEvent(GameEventType.RELIC_TRIGGERED, player, player, null, null, 0, text);
    }
}