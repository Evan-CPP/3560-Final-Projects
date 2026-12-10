package wordduel.match.api;

import wordduel.match.model.ScoringMode;

/**
 * JSON request body DTOs accepted by MatchController endpoints.
 */
public final class MatchRequests {

    private MatchRequests() {
    }

    public record CreateMatchRequest(String playerName, ScoringMode scoringMode) {
    }

    public record JoinMatchRequest(String playerName) {
    }

    public record SubmitWordRequest(String playerName, String word) {
    }
}
