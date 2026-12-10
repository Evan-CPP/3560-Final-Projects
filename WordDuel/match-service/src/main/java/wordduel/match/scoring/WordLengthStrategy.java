package wordduel.match.scoring;

import org.springframework.stereotype.Component;
import wordduel.match.model.ScoringMode;

/**
 * Deals 1 damage per letter in the submitted word.
 */
@Component
public class WordLengthStrategy implements ScoringStrategy {

    @Override
    public ScoringMode getMode() {
        return ScoringMode.WORD_LENGTH;
    }

    @Override
    public int calculateDamage(String word) {
        if (word == null || word.isBlank()) {
            return 0;
        }
        return word.trim().length();
    }
}
