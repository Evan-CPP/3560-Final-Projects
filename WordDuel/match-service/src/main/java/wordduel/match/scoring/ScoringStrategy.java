package wordduel.match.scoring;

import wordduel.match.model.ScoringMode;

/**
 * STRATEGY PATTERN:
 * Defines a pluggable algorithm for converting a valid English word into damage dealt.
 */
public interface ScoringStrategy {

    ScoringMode getMode();

    int calculateDamage(String word);
}
