package wordduel.stats.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import wordduel.stats.model.HallOfFameWord;
import wordduel.stats.service.StatsTracker;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Read-only REST API exposed by stats-service (:8082).
 */
@RestController
@RequestMapping("/api")
public class StatsController {

    private final StatsTracker statsTracker;

    public StatsController(StatsTracker statsTracker) {
        this.statsTracker = statsTracker;
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<PlayerStatsSummary>> getLeaderboard() {
        return ResponseEntity.ok(statsTracker.getLeaderboard());
    }

    @GetMapping("/players/{name}/stats")
    public ResponseEntity<?> getPlayerStats(@PathVariable String name) {
        try {
            return ResponseEntity.ok(statsTracker.getPlayerStats(name));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/hall-of-fame")
    public ResponseEntity<List<HallOfFameWord>> getHallOfFame(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsTracker.getHallOfFame(limit));
    }
}
