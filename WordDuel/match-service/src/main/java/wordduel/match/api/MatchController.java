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

/**
 * Thin REST API controller for match-service (:8081).
 * Delegates DTO mapping to MatchDtoMapper and error handling to GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchManager matchManager;
    private final MatchDtoMapper mapper;

    public MatchController(MatchManager matchManager, MatchDtoMapper mapper) {
        this.matchManager = matchManager;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<MatchView> createMatch(@RequestBody CreateMatchRequest request) {
        Match match = matchManager.createMatch(request.playerName(), request.scoringMode());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toView(match));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<MatchView> joinMatch(@PathVariable String id, @RequestBody JoinMatchRequest request) {
        Match match = matchManager.joinMatch(id, request.playerName());
        return ResponseEntity.ok(mapper.toView(match));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchView> getMatch(@PathVariable String id) {
        Match match = matchManager.getMatch(id);
        return ResponseEntity.ok(mapper.toView(match));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<SubmitWordResponse> submitWord(
            @PathVariable String id,
            @RequestBody SubmitWordRequest request) {
        TurnResult result = matchManager.submitWord(id, request.playerName(), request.word());
        Match updated = matchManager.getMatch(id);
        return ResponseEntity.ok(new SubmitWordResponse(result, mapper.toView(updated)));
    }
}
