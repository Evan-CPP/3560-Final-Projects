package wordduel.stats.repository;

import wordduel.stats.model.HallOfFameWord;
import wordduel.stats.model.PlayerRecord;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for player records and Hall of Fame entries,
 * decoupling storage from StatsTracker's ranking and aggregation logic.
 */
public interface StatsRepository {

    PlayerRecord getOrCreatePlayer(String playerName);

    Optional<PlayerRecord> findPlayer(String playerName);

    Collection<PlayerRecord> findAllPlayers();

    void addHallOfFameWord(HallOfFameWord entry);

    List<HallOfFameWord> findAllHallOfFameWords();
}
