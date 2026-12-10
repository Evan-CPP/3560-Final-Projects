package wordduel.match.api;

import org.springframework.stereotype.Component;
import wordduel.match.model.Match;

import java.util.ArrayList;

/**
 * Translates internal Match domain objects into API-safe MatchView DTOs.
 */
@Component
public class MatchDtoMapper {

    public MatchView toView(Match match) {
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
