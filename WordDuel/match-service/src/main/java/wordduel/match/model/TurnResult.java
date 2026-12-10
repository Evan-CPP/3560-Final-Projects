package wordduel.match.model;

/**
 * Summary of what happened during a single word submission turn.
 */
public record TurnResult(
        boolean accepted,
        String submittedWord,
        String message,
        int damageDealt,
        int selfPenalty,
        String definition,
        boolean matchFinished,
        String winnerName
) {
}
