package wordduel.events;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Objects;

/**
 * Published by match-service whenever a player submits a valid word.
 * Uses the Builder pattern to guarantee immutable, validated event payloads.
 */
@JsonDeserialize(builder = WordAcceptedEvent.Builder.class)
public final class WordAcceptedEvent {

    private final String matchId;
    private final String playerName;
    private final String word;
    private final String syllablePrompt;
    private final int damageDealt;
    private final String scoringMode;
    private final String timestamp;

    private WordAcceptedEvent(Builder builder) {
        this.matchId = builder.matchId;
        this.playerName = builder.playerName;
        this.word = builder.word;
        this.syllablePrompt = builder.syllablePrompt;
        this.damageDealt = builder.damageDealt;
        this.scoringMode = builder.scoringMode;
        this.timestamp = builder.timestamp != null ? builder.timestamp : Instant.now().toString();
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getMatchId() {
        return matchId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getWord() {
        return word;
    }

    public String getSyllablePrompt() {
        return syllablePrompt;
    }

    public int getDamageDealt() {
        return damageDealt;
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
        private String playerName;
        private String word;
        private String syllablePrompt;
        private int damageDealt;
        private String scoringMode;
        private String timestamp;

        public Builder matchId(String matchId) {
            this.matchId = matchId;
            return this;
        }

        public Builder playerName(String playerName) {
            this.playerName = playerName;
            return this;
        }

        public Builder word(String word) {
            this.word = word;
            return this;
        }

        public Builder syllablePrompt(String syllablePrompt) {
            this.syllablePrompt = syllablePrompt;
            return this;
        }

        public Builder damageDealt(int damageDealt) {
            this.damageDealt = damageDealt;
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

        public WordAcceptedEvent build() {
            requireNotBlank(matchId, "matchId");
            requireNotBlank(playerName, "playerName");
            requireNotBlank(word, "word");
            requireNotBlank(syllablePrompt, "syllablePrompt");
            requireNotBlank(scoringMode, "scoringMode");
            if (damageDealt < 0) {
                throw new IllegalArgumentException("damageDealt cannot be negative");
            }
            return new WordAcceptedEvent(this);
        }

        private static void requireNotBlank(String value, String fieldName) {
            if (Objects.isNull(value) || value.isBlank()) {
                throw new IllegalArgumentException(fieldName + " is required");
            }
        }
    }
}
