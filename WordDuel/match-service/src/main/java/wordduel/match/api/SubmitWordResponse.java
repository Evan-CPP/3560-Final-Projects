package wordduel.match.api;

import wordduel.match.model.TurnResult;

/**
 * Response returned after a word submission, combining the turn outcome with the updated match snapshot.
 */
public record SubmitWordResponse(TurnResult turnResult, MatchView match) {
}
