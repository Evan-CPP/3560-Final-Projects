package wordduel.stats.model;

/**
 * Mutable in-memory record tracking a single player's career stats inside stats-service.
 */
public class PlayerRecord {

    private final String playerName;
    private int wins;
    private int losses;
    private int currentStreak;
    private int bestStreak;
    private int totalWordsPlayed;
    private int totalWordLength;
    private int totalDamageDealt;

    public PlayerRecord(String playerName) {
        this.playerName = playerName;
    }

    public synchronized void recordWord(String word, int damageDealt) {
        this.totalWordsPlayed++;
        this.totalWordLength += word.length();
        this.totalDamageDealt += damageDealt;
    }

    public synchronized void recordWin() {
        this.wins++;
        this.currentStreak++;
        if (this.currentStreak > this.bestStreak) {
            this.bestStreak = this.currentStreak;
        }
    }

    public synchronized void recordLoss() {
        this.losses++;
        this.currentStreak = 0;
    }

    public String getPlayerName() {
        return playerName;
    }

    public synchronized int getWins() {
        return wins;
    }

    public synchronized int getLosses() {
        return losses;
    }

    public synchronized int getCurrentStreak() {
        return currentStreak;
    }

    public synchronized int getBestStreak() {
        return bestStreak;
    }

    public synchronized int getTotalWordsPlayed() {
        return totalWordsPlayed;
    }

    public synchronized int getTotalDamageDealt() {
        return totalDamageDealt;
    }

    public synchronized double getAverageWordLength() {
        if (totalWordsPlayed == 0) {
            return 0.0;
        }
        return Math.round(((double) totalWordLength / totalWordsPlayed) * 100.0) / 100.0;
    }

    public synchronized double getWinRate() {
        int totalMatches = wins + losses;
        if (totalMatches == 0) {
            return 0.0;
        }
        return Math.round(((double) wins / totalMatches) * 1000.0) / 10.0;
    }
}
