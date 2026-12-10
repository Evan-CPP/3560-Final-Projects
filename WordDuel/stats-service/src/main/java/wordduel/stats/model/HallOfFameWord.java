package wordduel.stats.model;

/**
 * Immutable entry in the global Hall of Fame vocabulary log.
 */
public record HallOfFameWord(
        String word,
        String playerName,
        int damageDealt,
        int wordLength,
        String scoringMode,
        String matchId,
        String timestamp
) {
}
