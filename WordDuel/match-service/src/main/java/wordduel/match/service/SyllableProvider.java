package wordduel.match.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * Supplies common, playable 2-3 letter English syllables for each round.
 */
@Component
public class SyllableProvider {

    private static final List<String> SYLLABLES = List.of(
            "STR", "ING", "ART", "EST", "ENT", "PRO", "TER", "COM",
            "CON", "PRE", "OUT", "AND", "ION", "ATE", "VER", "EAR",
            "TRA", "STA", "CHA", "PLA", "ACT", "MAN", "LIN", "PAR"
    );

    private final Random random = new Random();

    public String nextSyllable(String previousSyllable) {
        String candidate = SYLLABLES.get(random.nextInt(SYLLABLES.size()));
        if (previousSyllable != null && candidate.equalsIgnoreCase(previousSyllable)) {
            int nextIndex = (SYLLABLES.indexOf(candidate) + 1) % SYLLABLES.size();
            return SYLLABLES.get(nextIndex);
        }
        return candidate;
    }
}
