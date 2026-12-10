package cardgame.memento;

import cardgame.card.Card;
import cardgame.core.DeckManager;
import cardgame.core.Enemy;
import cardgame.core.EnemyIntent;
import cardgame.core.Player;
import cardgame.core.StatusEffect;
import cardgame.event.StatsTrackerListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class GameMemento {
    private final String label;
    private final int encounterIndex;
    private final int turnNumber;
    private final String stateName;

    // Player snapshot
    private final int playerHp;
    private final int playerBlock;
    private final Map<StatusEffect, Integer> playerStatuses;
    private final int playerEnergy;
    private final List<Card> masterDeck;
    private final List<Card> drawPile;
    private final List<Card> hand;
    private final List<Card> discardPile;

    // Enemy snapshot (optional if saved outside combat, e.g., during reward draft)
    private final boolean hasEnemy;
    private final String enemyName;
    private final int enemyMaxHp;
    private final int enemyHp;
    private final int enemyBlock;
    private final Map<StatusEffect, Integer> enemyStatuses;
    private final int enemyTurnIndex;
    private final EnemyIntent enemyIntent;

    // Reward choices & telemetry snapshot
    private final List<Card> rewardChoices;
    private final StatsTrackerListener.StatsSnapshot statsSnapshot;

    private GameMemento(
            String label,
            int encounterIndex,
            int turnNumber,
            String stateName,
            Player player,
            Enemy enemy,
            List<Card> rewardChoices,
            StatsTrackerListener.StatsSnapshot statsSnapshot
    ) {
        this.label = label;
        this.encounterIndex = encounterIndex;
        this.turnNumber = turnNumber;
        this.stateName = stateName;

        DeckManager deck = player.getDeckManager();
        this.playerHp = player.getHp();
        this.playerBlock = player.getBlock();
        this.playerStatuses = player.getStatusesSnapshot();
        this.playerEnergy = player.getEnergy();
        this.masterDeck = copyCards(deck.getMasterDeck());
        this.drawPile = copyCards(deck.getDrawPile());
        this.hand = copyCards(deck.getHand());
        this.discardPile = copyCards(deck.getDiscardPile());

        if (enemy != null) {
            this.hasEnemy = true;
            this.enemyName = enemy.getName();
            this.enemyMaxHp = enemy.getMaxHp();
            this.enemyHp = enemy.getHp();
            this.enemyBlock = enemy.getBlock();
            this.enemyStatuses = enemy.getStatusesSnapshot();
            this.enemyTurnIndex = enemy.getTurnIndex();
            this.enemyIntent = enemy.getCurrentIntent();
        } else {
            this.hasEnemy = false;
            this.enemyName = null;
            this.enemyMaxHp = 0;
            this.enemyHp = 0;
            this.enemyBlock = 0;
            this.enemyStatuses = Map.of();
            this.enemyTurnIndex = 0;
            this.enemyIntent = null;
        }

        this.rewardChoices = (rewardChoices == null) ? List.of() : copyCards(rewardChoices);
        this.statsSnapshot = statsSnapshot;
    }

    public static GameMemento capture(
            String label,
            int encounterIndex,
            int turnNumber,
            String stateName,
            Player player,
            Enemy enemy,
            List<Card> rewardChoices,
            StatsTrackerListener.StatsSnapshot statsSnapshot
    ) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Checkpoint label must not be blank.");
        }
        if (encounterIndex < 0) {
            throw new IllegalArgumentException("Encounter index cannot be negative.");
        }
        if (turnNumber < 0) {
            throw new IllegalArgumentException("Turn number cannot be negative.");
        }
        if (stateName == null || stateName.isBlank()) {
            throw new IllegalArgumentException("State name must not be blank.");
        }
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        return new GameMemento(
                label, encounterIndex, turnNumber, stateName,
                player, enemy, rewardChoices, statsSnapshot
        );
    }

    public String getLabel() {
        return label;
    }

    public int getEncounterIndex() {
        return encounterIndex;
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public String getStateName() {
        return stateName;
    }

    public int getPlayerHp() {
        return playerHp;
    }

    public int getPlayerBlock() {
        return playerBlock;
    }

    public Map<StatusEffect, Integer> getPlayerStatuses() {
        return playerStatuses;
    }

    public int getPlayerEnergy() {
        return playerEnergy;
    }

    public List<Card> getMasterDeck() {
        return copyCards(masterDeck);
    }

    public List<Card> getDrawPile() {
        return copyCards(drawPile);
    }

    public List<Card> getHand() {
        return copyCards(hand);
    }

    public List<Card> getDiscardPile() {
        return copyCards(discardPile);
    }

    public boolean hasEnemy() {
        return hasEnemy;
    }

    public String getEnemyName() {
        return enemyName;
    }

    public int getEnemyMaxHp() {
        return enemyMaxHp;
    }

    public int getEnemyHp() {
        return enemyHp;
    }

    public int getEnemyBlock() {
        return enemyBlock;
    }

    public Map<StatusEffect, Integer> getEnemyStatuses() {
        return enemyStatuses;
    }

    public int getEnemyTurnIndex() {
        return enemyTurnIndex;
    }

    public EnemyIntent getEnemyIntent() {
        return enemyIntent;
    }

    public List<Card> getRewardChoices() {
        return copyCards(rewardChoices);
    }

    public StatsTrackerListener.StatsSnapshot getStatsSnapshot() {
        return statsSnapshot;
    }

    public void restorePlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        player.restorePlayerState(
                playerHp,
                playerBlock,
                playerStatuses,
                playerEnergy,
                masterDeck,
                drawPile,
                hand,
                discardPile
        );
    }

    public void restoreEnemy(Enemy enemy) {
        if (!hasEnemy || enemy == null) {
            return;
        }
        enemy.restoreEnemyState(enemyHp, enemyBlock, enemyStatuses, enemyTurnIndex, enemyIntent);
    }

    public void restoreStats(StatsTrackerListener statsTracker) {
        if (statsTracker != null && statsSnapshot != null) {
            statsTracker.restore(statsSnapshot);
        }
    }

    private static List<Card> copyCards(List<Card> source) {
        List<Card> copies = new ArrayList<>(source.size());
        for (Card card : source) {
            copies.add(card.copy());
        }
        return Collections.unmodifiableList(copies);
    }
}