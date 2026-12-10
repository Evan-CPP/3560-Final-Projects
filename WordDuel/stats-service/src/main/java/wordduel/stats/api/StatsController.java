package wordduel.stats.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import wordduel.stats.model.HallOfFameWord;
import wordduel.stats.service.StatsTracker;

import java.util.List;

/**
 * Thin read-only REST API exposed by stats-service (:8082).
 * Error handling is centralized in StatsExceptionHandler.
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
    public ResponseEntity<PlayerStatsSummary> getPlayerStats(@PathVariable String name) {
        return ResponseEntity.ok(statsTracker.getPlayerStats(name));
    }

    @GetMapping("/hall-of-fame")
    public ResponseEntity<List<HallOfFameWord>> getHallOfFame(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsTracker.getHallOfFame(limit));
    }
}
