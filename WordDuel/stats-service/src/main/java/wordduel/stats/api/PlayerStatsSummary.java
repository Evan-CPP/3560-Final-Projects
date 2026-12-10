package wordduel.stats.api;

/**
 * BUILDER PATTERN:
 * Immutable DTO returned by stats-service endpoints for player profiles and leaderboard rows.
 */
public final class PlayerStatsSummary {

    private final String playerName;
    private final int wins;
    private final int losses;
    private final double winRatePercent;
    private final int currentStreak;
    private final int bestStreak;
    private final int totalWordsPlayed;
    private final double averageWordLength;
    private final int totalDamageDealt;

    private PlayerStatsSummary(Builder builder) {
        this.playerName = builder.playerName;
        this.wins = builder.wins;
        this.losses = builder.losses;
        this.winRatePercent = builder.winRatePercent;
        this.currentStreak = builder.currentStreak;
        this.bestStreak = builder.bestStreak;
        this.totalWordsPlayed = builder.totalWordsPlayed;
        this.averageWordLength = builder.averageWordLength;
        this.totalDamageDealt = builder.totalDamageDealt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public double getWinRatePercent() {
        return winRatePercent;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public int getTotalWordsPlayed() {
        return totalWordsPlayed;
    }

    public double getAverageWordLength() {
        return averageWordLength;
    }

    public int getTotalDamageDealt() {
        return totalDamageDealt;
    }

    public static final class Builder {
        private String playerName;
        private int wins;
        private int losses;
        private double winRatePercent;
        private int currentStreak;
        private int bestStreak;
        private int totalWordsPlayed;
        private double averageWordLength;
        private int totalDamageDealt;

        public Builder playerName(String playerName) {
            this.playerName = playerName;
            return this;
        }

        public Builder wins(int wins) {
            this.wins = wins;
            return this;
        }

        public Builder losses(int losses) {
            this.losses = losses;
            return this;
        }

        public Builder winRatePercent(double winRatePercent) {
            this.winRatePercent = winRatePercent;
            return this;
        }

        public Builder currentStreak(int currentStreak) {
            this.currentStreak = currentStreak;
            return this;
        }

        public Builder bestStreak(int bestStreak) {
            this.bestStreak = bestStreak;
            return this;
        }

        public Builder totalWordsPlayed(int totalWordsPlayed) {
            this.totalWordsPlayed = totalWordsPlayed;
            return this;
        }

        public Builder averageWordLength(double averageWordLength) {
            this.averageWordLength = averageWordLength;
            return this;
        }

        public Builder totalDamageDealt(int totalDamageDealt) {
            this.totalDamageDealt = totalDamageDealt;
            return this;
        }

        public PlayerStatsSummary build() {
            if (playerName == null || playerName.isBlank()) {
                throw new IllegalArgumentException("playerName is required");
            }
            return new PlayerStatsSummary(this);
        }
    }
}
