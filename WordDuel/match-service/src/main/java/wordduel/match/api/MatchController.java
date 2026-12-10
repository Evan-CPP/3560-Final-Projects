package wordduel.match.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import wordduel.match.api.MatchRequests.CreateMatchRequest;
import wordduel.match.api.MatchRequests.JoinMatchRequest;
import wordduel.match.api.MatchRequests.SubmitWordRequest;
import wordduel.match.model.Match;
import wordduel.match.model.TurnResult;
import wordduel.match.service.MatchManager;

import java.util.ArrayList;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * REST API controller for match-service (:8081).
 */
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchManager matchManager;

    public MatchController(MatchManager matchManager) {
        this.matchManager = matchManager;
    }

    @PostMapping
    public ResponseEntity<?> createMatch(@RequestBody CreateMatchRequest request) {
        try {
            Match match = matchManager.createMatch(request.playerName(), request.scoringMode());
            return ResponseEntity.status(HttpStatus.CREATED).body(toView(match));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinMatch(@PathVariable String id, @RequestBody JoinMatchRequest request) {
        try {
            Match match = matchManager.joinMatch(id, request.playerName());
            return ResponseEntity.ok(toView(match));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMatch(@PathVariable String id) {
        try {
            Match match = matchManager.getMatch(id);
            return ResponseEntity.ok(toView(match));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<?> submitWord(@PathVariable String id, @RequestBody SubmitWordRequest request) {
        try {
            TurnResult result = matchManager.submitWord(id, request.playerName(), request.word());
            Match updated = matchManager.getMatch(id);
            return ResponseEntity.ok(new SubmitWordResponse(result, toView(updated)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    private MatchView toView(Match match) {
        return new MatchView(
                match.getId(),
                match.getStatusName(),
                match.getScoringMode().name(),
                match.getPlayer1().getName(),
                match.getPlayer1().getHp(),
                match.getPlayer1().getMaxHp(),
                match.getPlayer2() != null ? match.getPlayer2().getName() : null,
                match.getPlayer2() != null ? match.getPlayer2().getHp() : 0,
                match.getPlayer2() != null ? match.getPlayer2().getMaxHp() : 0,
                match.getCurrentTurnPlayerName(),
                match.getCurrentSyllable(),
                match.getTurnCount(),
                new ArrayList<>(match.getUsedWords()),
                match.getWinnerName(),
                match.getLastActionSummary()
        );
    }
}
