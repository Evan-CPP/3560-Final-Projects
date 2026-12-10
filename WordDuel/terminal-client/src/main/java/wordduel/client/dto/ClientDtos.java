package wordduel.client.dto;

import java.util.List;

/**
 * Lightweight client-side DTOs matching JSON payloads from match-service (:8081)
 * and stats-service (:8082).
 */
public final class ClientDtos {

    private ClientDtos() {
    }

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

    public record SubmitWordResponse(TurnResult turnResult, MatchView match) {
    }

    public record PlayerStatsDto(
            String playerName,
            int wins,
            int losses,
            double winRatePercent,
            int currentStreak,
            int bestStreak,
            int totalWordsPlayed,
            double averageWordLength,
            int totalDamageDealt
    ) {
    }

    public record HallOfFameDto(
            String word,
            String playerName,
            int damageDealt,
            int wordLength,
            String scoringMode,
            String matchId,
            String timestamp
    ) {
    }
}
