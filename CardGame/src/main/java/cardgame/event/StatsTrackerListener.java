package cardgame.event;

import cardgame.core.Player;

public class StatsTrackerListener implements GameEventListener {

    public record StatsSnapshot(
            int cardsPlayed,
            int totalDamageDealt,
            int totalDamageTaken,
            int turnsEnded,
            int enemiesDefeated,
            int relicTriggers
    ) {
    }

    private int cardsPlayed;
    private int totalDamageDealt;
    private int totalDamageTaken;
    private int turnsEnded;
    private int enemiesDefeated;
    private int relicTriggers;

    @Override
    public void onEvent(GameEvent event) {
        if (event == null) {
            return;
        }
        switch (event.type()) {
            case CARD_PLAYED -> cardsPlayed++;
            case DAMAGE_DEALT -> {
                if (event.source() instanceof Player) {
                    totalDamageDealt += event.amount();
                } else if (event.target() instanceof Player) {
                    totalDamageTaken += event.amount();
                }
            }
            case TURN_ENDED -> turnsEnded++;
            case ENEMY_DEFEATED -> enemiesDefeated++;
            case RELIC_TRIGGERED -> relicTriggers++;
        }
    }

    public int getCardsPlayed() {
        return cardsPlayed;
    }

    public int getTotalDamageDealt() {
        return totalDamageDealt;
    }

    public int getTotalDamageTaken() {
        return totalDamageTaken;
    }

    public int getTurnsEnded() {
        return turnsEnded;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public int getRelicTriggers() {
        return relicTriggers;
    }

    public StatsSnapshot snapshot() {
        return new StatsSnapshot(
                cardsPlayed,
                totalDamageDealt,
                totalDamageTaken,
                turnsEnded,
                enemiesDefeated,
                relicTriggers
        );
    }

    public void restore(StatsSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        this.cardsPlayed = snapshot.cardsPlayed();
        this.totalDamageDealt = snapshot.totalDamageDealt();
        this.totalDamageTaken = snapshot.totalDamageTaken();
        this.turnsEnded = snapshot.turnsEnded();
        this.enemiesDefeated = snapshot.enemiesDefeated();
        this.relicTriggers = snapshot.relicTriggers();
    }

    public String formatSummary() {
        return "Run Stats -> Cards Played: " + cardsPlayed
                + " | Damage Dealt: " + totalDamageDealt
                + " | Damage Taken: " + totalDamageTaken
                + " | Turns Ended: " + turnsEnded
                + " | Enemies Defeated: " + enemiesDefeated
                + " | Relic Triggers: " + relicTriggers;
    }
}