package wordduel.stats.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.WordAcceptedEvent;
import wordduel.stats.api.PlayerStatsSummary;
import wordduel.stats.model.HallOfFameWord;
import wordduel.stats.model.PlayerRecord;
import wordduel.stats.repository.InMemoryStatsRepository;
import wordduel.stats.repository.StatsRepository;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Aggregates game events and computes leaderboards, player profiles, and Hall of Fame rankings.
 * Storage is delegated to StatsRepository for clean separation of concerns.
 */
@Service
public class StatsTracker {

    private final StatsRepository repository;

    @Autowired
    public StatsTracker(StatsRepository repository) {
        this.repository = repository;
    }

    public StatsTracker() {
        this(new InMemoryStatsRepository());
    }

    public void recordWordAccepted(WordAcceptedEvent event) {
        PlayerRecord record = repository.getOrCreatePlayer(event.getPlayerName());
        record.recordWord(event.getWord(), event.getDamageDealt());

        repository.addHallOfFameWord(new HallOfFameWord(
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
        repository.getOrCreatePlayer(event.getWinnerName()).recordWin();
        repository.getOrCreatePlayer(event.getLoserName()).recordLoss();
    }

    public List<PlayerStatsSummary> getLeaderboard() {
        return repository.findAllPlayers().stream()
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
        PlayerRecord record = repository.findPlayer(playerName)
                .orElseThrow(() -> new NoSuchElementException("No stats recorded yet for player: " + playerName));
        return toSummary(record);
    }

    public List<HallOfFameWord> getHallOfFame(int limit) {
        int safeLimit = Math.max(1, limit);
        return repository.findAllHallOfFameWords().stream()
                .sorted(Comparator
                        .comparingInt(HallOfFameWord::damageDealt).reversed()
                        .thenComparing(Comparator.comparingInt(HallOfFameWord::wordLength).reversed())
                        .thenComparing(HallOfFameWord::word))
                .limit(safeLimit)
                .toList();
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
