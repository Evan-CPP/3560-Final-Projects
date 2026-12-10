package wordduel.match.scoring;

import org.springframework.stereotype.Component;
import wordduel.match.model.ScoringMode;

import java.util.Locale;
import java.util.Map;

/**
 * Deals damage equal to the sum of standard Scrabble letter values.
 */
@Component
public class ScrabbleScoreStrategy implements ScoringStrategy {

    private static final Map<Character, Integer> LETTER_VALUES = Map.ofEntries(
            Map.entry('A', 1), Map.entry('E', 1), Map.entry('I', 1), Map.entry('O', 1),
            Map.entry('U', 1), Map.entry('L', 1), Map.entry('N', 1), Map.entry('S', 1),
            Map.entry('T', 1), Map.entry('R', 1),
            Map.entry('D', 2), Map.entry('G', 2),
            Map.entry('B', 3), Map.entry('C', 3), Map.entry('M', 3), Map.entry('P', 3),
            Map.entry('F', 4), Map.entry('H', 4), Map.entry('V', 4), Map.entry('W', 4),
            Map.entry('Y', 4),
            Map.entry('K', 5),
            Map.entry('J', 8), Map.entry('X', 8),
            Map.entry('Q', 10), Map.entry('Z', 10)
    );

    @Override
    public ScoringMode getMode() {
        return ScoringMode.SCRABBLE;
    }

    @Override
    public int calculateDamage(String word) {
        if (word == null || word.isBlank()) {
            return 0;
        }
        int total = 0;
        for (char c : word.trim().toUpperCase(Locale.ROOT).toCharArray()) {
            total += LETTER_VALUES.getOrDefault(c, 0);
        }
        return total;
    }
}
