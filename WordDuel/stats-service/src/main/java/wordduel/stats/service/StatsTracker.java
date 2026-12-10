package wordduel.stats.service;

import org.springframework.stereotype.Service;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.WordAcceptedEvent;
import wordduel.stats.api.PlayerStatsSummary;
import wordduel.stats.model.HallOfFameWord;
import wordduel.stats.model.PlayerRecord;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Processes incoming game events and serves leaderboard, player stats, and Hall of Fame queries.
 */
@Service
public class StatsTracker {

    private final Map<String, PlayerRecord> players = new ConcurrentHashMap<>();
    private final List<HallOfFameWord> hallOfFame = new CopyOnWriteArrayList<>();

    public void recordWordAccepted(WordAcceptedEvent event) {
        PlayerRecord record = getOrCreatePlayer(event.getPlayerName());
        record.recordWord(event.getWord(), event.getDamageDealt());

        hallOfFame.add(new HallOfFameWord(
                event.getWord(),
                event.getPlayerName(),
                event.getDamageDealt(),
                event.getWord().length(),
                event.getScoringMode(),
                event.getMatchId(),
                event.getTimestamp()
        ));
    }

    public void recordMatchFinished(MatchFinishedEvent event) {
        getOrCreatePlayer(event.getWinnerName()).recordWin();
        getOrCreatePlayer(event.getLoserName()).recordLoss();
    }

    public List<PlayerStatsSummary> getLeaderboard() {
        return players.values().stream()
                .map(this::toSummary)
                .sorted(Comparator
                        .comparingInt(PlayerStatsSummary::getWins).reversed()
                        .thenComparing(Comparator.comparingDouble(PlayerStatsSummary::getWinRatePercent).reversed())
                        .thenComparing(Comparator.comparingInt(PlayerStatsSummary::getTotalDamageDealt).reversed())
                        .thenComparing(PlayerStatsSummary::getPlayerName))
                .toList();
    }

    public PlayerStatsSummary getPlayerStats(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name is required");
        }
        PlayerRecord record = players.get(normalizeKey(playerName));
        if (record == null) {
            throw new NoSuchElementException("No stats recorded yet for player: " + playerName);
        }
        return toSummary(record);
    }

    public List<HallOfFameWord> getHallOfFame(int limit) {
        int safeLimit = Math.max(1, limit);
        return hallOfFame.stream()
                .sorted(Comparator
                        .comparingInt(HallOfFameWord::damageDealt).reversed()
                        .thenComparing(Comparator.comparingInt(HallOfFameWord::wordLength).reversed())
                        .thenComparing(HallOfFameWord::word))
                .limit(safeLimit)
                .toList();
    }

    private PlayerRecord getOrCreatePlayer(String playerName) {
        String key = normalizeKey(playerName);
        return players.computeIfAbsent(key, ignored -> new PlayerRecord(playerName.trim()));
    }

    private String normalizeKey(String playerName) {
        return playerName.trim().toLowerCase(Locale.ROOT);
    }

    private PlayerStatsSummary toSummary(PlayerRecord record) {
        return PlayerStatsSummary.builder()
                .playerName(record.getPlayerName())
                .wins(record.getWins())
                .losses(record.getLosses())
                .winRatePercent(record.getWinRate())
                .currentStreak(record.getCurrentStreak())
                .bestStreak(record.getBestStreak())
                .totalWordsPlayed(record.getTotalWordsPlayed())
                .averageWordLength(record.getAverageWordLength())
                .totalDamageDealt(record.getTotalDamageDealt())
                .build();
    }
}
