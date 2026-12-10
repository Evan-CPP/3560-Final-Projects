package wordduel.stats.repository;

import org.springframework.stereotype.Repository;
import wordduel.stats.model.HallOfFameWord;
import wordduel.stats.model.PlayerRecord;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe in-memory implementation of StatsRepository.
 */
@Repository
public class InMemoryStatsRepository implements StatsRepository {

    private final Map<String, PlayerRecord> players = new ConcurrentHashMap<>();
    private final List<HallOfFameWord> hallOfFame = new CopyOnWriteArrayList<>();

    @Override
    public PlayerRecord getOrCreatePlayer(String playerName) {
        String key = normalizeKey(playerName);
        return players.computeIfAbsent(key, ignored -> new PlayerRecord(playerName.trim()));
    }

    @Override
    public Optional<PlayerRecord> findPlayer(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(players.get(normalizeKey(playerName)));
    }

    @Override
    public Collection<PlayerRecord> findAllPlayers() {
        return Collections.unmodifiableCollection(players.values());
    }

    @Override
    public void addHallOfFameWord(HallOfFameWord entry) {
        hallOfFame.add(entry);
    }

    @Override
    public List<HallOfFameWord> findAllHallOfFameWords() {
        return Collections.unmodifiableList(hallOfFame);
    }

    private String normalizeKey(String playerName) {
        return playerName.trim().toLowerCase(Locale.ROOT);
    }
}
