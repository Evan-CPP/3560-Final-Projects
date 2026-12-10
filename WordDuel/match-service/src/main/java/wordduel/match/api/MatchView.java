package wordduel.match.api;

import java.util.List;

/**
 * Clean JSON snapshot of a Match returned to terminal clients.
 */
public record MatchView(
        String id,
        String status,
        String scoringMode,
        String player1Name,
        int player1Hp,
        int player1MaxHp,
        String player2Name,
        int player2Hp,
        int player2MaxHp,
        String currentTurnPlayerName,
        String currentSyllable,
        int turnCount,
        List<String> usedWords,
        String winnerName,
        String lastActionSummary
) {
}
