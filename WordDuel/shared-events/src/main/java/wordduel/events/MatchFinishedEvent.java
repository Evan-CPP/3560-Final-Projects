package wordduel.events;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Objects;

/**
 * Published by match-service when a match ends and a winner is crowned.
 * Uses the Builder pattern for clean, immutable event construction.
 */
@JsonDeserialize(builder = MatchFinishedEvent.Builder.class)
public final class MatchFinishedEvent {

    private final String matchId;
    private final String winnerName;
    private final String loserName;
    private final int totalTurns;
    private final String scoringMode;
    private final String timestamp;

    private MatchFinishedEvent(Builder builder) {
        this.matchId = builder.matchId;
        this.winnerName = builder.winnerName;
        this.loserName = builder.loserName;
        this.totalTurns = builder.totalTurns;
        this.scoringMode = builder.scoringMode;
        this.timestamp = builder.timestamp != null ? builder.timestamp : Instant.now().toString();
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getMatchId() {
        return matchId;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public String getLoserName() {
        return loserName;
    }

    public int getTotalTurns() {
        return totalTurns;
    }

    public String getScoringMode() {
        return scoringMode;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static final class Builder {
        private String matchId;
        private String winnerName;
        private String loserName;
        private int totalTurns;
        private String scoringMode;
        private String timestamp;

        public Builder matchId(String matchId) {
            this.matchId = matchId;
            return this;
        }

        public Builder winnerName(String winnerName) {
            this.winnerName = winnerName;
            return this;
        }

        public Builder loserName(String loserName) {
            this.loserName = loserName;
            return this;
        }

        public Builder totalTurns(int totalTurns) {
            this.totalTurns = totalTurns;
            return this;
        }

        public Builder scoringMode(String scoringMode) {
            this.scoringMode = scoringMode;
            return this;
        }

        public Builder timestamp(String timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public MatchFinishedEvent build() {
            requireNotBlank(matchId, "matchId");
            requireNotBlank(winnerName, "winnerName");
            requireNotBlank(loserName, "loserName");
            requireNotBlank(scoringMode, "scoringMode");
            if (totalTurns < 0) {
                throw new IllegalArgumentException("totalTurns cannot be negative");
            }
            return new MatchFinishedEvent(this);
        }

        private static void requireNotBlank(String value, String fieldName) {
            if (Objects.isNull(value) || value.isBlank()) {
                throw new IllegalArgumentException(fieldName + " is required");
            }
        }
    }
}
