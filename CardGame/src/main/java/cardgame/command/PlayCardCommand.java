package cardgame.command;

import cardgame.card.Card;
import cardgame.core.DeckManager;
import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.event.EventBus;
import cardgame.event.GameEvent;
import cardgame.event.StatsTrackerListener;

import java.util.List;
import java.util.Map;

public class PlayCardCommand implements GameCommand {
    private final Player player;
    private final Enemy enemy;
    private final int handIndex;
    private final EventBus eventBus;
    private final StatsTrackerListener statsTracker;

    private boolean executed;
    private String playedCardName = "Card";

    // Pre-play snapshot for exact undo
    private int prevPlayerHp;
    private int prevPlayerBlock;
    private Map<StatusEffect, Integer> prevPlayerStatuses;
    private int prevPlayerEnergy;
    private List<Card> prevMasterDeck;
    private List<Card> prevDrawPile;
    private List<Card> prevHand;
    private List<Card> prevDiscardPile;

    private int prevEnemyHp;
    private int prevEnemyBlock;
    private Map<StatusEffect, Integer> prevEnemyStatuses;
    private int prevEnemyTurnIndex;
    private EnemyIntent prevEnemyIntent;

    private StatsTrackerListener.StatsSnapshot prevStats;

    public PlayCardCommand(Player player, Enemy enemy, int handIndex, EventBus eventBus) {
        this(player, enemy, handIndex, eventBus, null);
    }

    public PlayCardCommand(
            Player player,
            Enemy enemy,
            int handIndex,
            EventBus eventBus,
            StatsTrackerListener statsTracker
    ) {
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        if (enemy == null) {
            throw new IllegalArgumentException("Enemy must not be null.");
        }
        this.player = player;
        this.enemy = enemy;
        this.handIndex = handIndex;
        this.eventBus = eventBus;
        this.statsTracker = statsTracker;
    }

    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("PlayCardCommand has already been executed.");
        }
        if (!enemy.isAlive()) {
            throw new IllegalStateException("Cannot play a card when the enemy is already defeated.");
        }

        DeckManager deck = player.getDeckManager();
        List<Card> currentHand = deck.getHand();
        if (handIndex < 0 || handIndex >= currentHand.size()) {
            throw new IllegalArgumentException(
                    "Invalid card number. Choose between 1 and " + currentHand.size() + "."
            );
        }

        Card card = currentHand.get(handIndex);
        if (!player.canAfford(card)) {
            throw new IllegalStateException(
                    "Not enough energy to play " + card.getName()
                            + " (Cost " + card.getCost() + ", Energy " + player.getEnergy() + ")."
            );
        }

        capturePrePlaySnapshot();

        // Remove card from hand first so draw effects cannot redraw the card being played
        Card playedCard = deck.removeCardFromHand(handIndex);
        this.playedCardName = playedCard.getName();
        player.spendEnergy(playedCard.getCost());

        int enemyHpBefore = enemy.getHp();
        playedCard.play(player, enemy);
        deck.discardCard(playedCard);

        int hpLost = enemyHpBefore - enemy.getHp();
        if (eventBus != null) {
            eventBus.publish(GameEvent.cardPlayed(player, playedCard));
            if (hpLost > 0) {
                eventBus.publish(GameEvent.damageDealt(player, enemy, hpLost));
            }
        }

        executed = true;
    }

    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Cannot undo a command that has not been executed.");
        }

        player.restorePlayerState(
                prevPlayerHp,
                prevPlayerBlock,
                prevPlayerStatuses,
                prevPlayerEnergy,
                prevMasterDeck,
                prevDrawPile,
                prevHand,
                prevDiscardPile
        );
        enemy.restoreEnemyState(
                prevEnemyHp,
                prevEnemyBlock,
                prevEnemyStatuses,
                prevEnemyTurnIndex,
                prevEnemyIntent
        );
        if (statsTracker != null && prevStats != null) {
            statsTracker.restore(prevStats);
        }

        executed = false;
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public String getDescription() {
        return "Play " + playedCardName;
    }

    private void capturePrePlaySnapshot() {
        DeckManager deck = player.getDeckManager();
        prevPlayerHp = player.getHp();
        prevPlayerBlock = player.getBlock();
        prevPlayerStatuses = player.getStatusesSnapshot();
        prevPlayerEnergy = player.getEnergy();
        prevMasterDeck = deck.copyPile(deck.getMasterDeck());
        prevDrawPile = deck.copyPile(deck.getDrawPile());
        prevHand = deck.copyPile(deck.getHand());
        prevDiscardPile = deck.copyPile(deck.getDiscardPile());

        prevEnemyHp = enemy.getHp();
        prevEnemyBlock = enemy.getBlock();
        prevEnemyStatuses = enemy.getStatusesSnapshot();
        prevEnemyTurnIndex = enemy.getTurnIndex();
        prevEnemyIntent = enemy.getCurrentIntent();

        if (statsTracker != null) {
            prevStats = statsTracker.snapshot();
        }
    }
}