package wordduel.match.service;

import org.springframework.stereotype.Component;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.WordAcceptedEvent;
import wordduel.match.dictionary.DictionaryClient;
import wordduel.match.messaging.MatchEventPublisher;
import wordduel.match.model.Match;
import wordduel.match.model.ScoringMode;
import wordduel.match.scoring.ScoringStrategy;
import wordduel.match.validation.DictionaryLookupHandler;
import wordduel.match.validation.NotAlreadyUsedHandler;
import wordduel.match.validation.PromptContainsHandler;
import wordduel.match.validation.ValidationResult;
import wordduel.match.validation.WordValidationHandler;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete Template Method implementation wiring our validation chain,
 * scoring strategies, syllable provider, and RabbitMQ event publisher together.
 */
@Component
public class StandardTurnProcessor extends TurnProcessor {

    private final WordValidationHandler validationChain;
    private final Map<ScoringMode, ScoringStrategy> strategies = new EnumMap<>(ScoringMode.class);
    private final SyllableProvider syllableProvider;
    private final MatchEventPublisher eventPublisher;

    public StandardTurnProcessor(
            DictionaryClient dictionaryClient,
            List<ScoringStrategy> strategyList,
            SyllableProvider syllableProvider,
            MatchEventPublisher eventPublisher) {
        this.validationChain = new PromptContainsHandler();
        this.validationChain
                .setNext(new NotAlreadyUsedHandler())
                .setNext(new DictionaryLookupHandler(dictionaryClient));

        for (ScoringStrategy strategy : strategyList) {
            this.strategies.put(strategy.getMode(), strategy);
        }
        this.syllableProvider = syllableProvider;
        this.eventPublisher = eventPublisher;
    }

    @Override
    protected ValidationResult validateWord(Match match, String word) {
        return validationChain.validate(match, word);
    }

    @Override
    protected int calculateDamage(Match match, String word) {
        ScoringStrategy strategy = strategies.get(match.getScoringMode());
        if (strategy == null) {
            throw new IllegalStateException("No scoring strategy registered for " + match.getScoringMode());
        }
        return strategy.calculateDamage(word);
    }

    @Override
    protected String pickNextSyllable(String previousSyllable) {
        return syllableProvider.nextSyllable(previousSyllable);
    }

    @Override
    protected void publishEvents(
            Match match,
            String playerName,
            String word,
            String syllablePrompt,
            boolean wordAccepted,
            int damageDealt,
            boolean matchFinished) {

        if (wordAccepted) {
            WordAcceptedEvent wordEvent = WordAcceptedEvent.builder()
                    .matchId(match.getId())
                    .playerName(playerName)
                    .word(word)
                    .syllablePrompt(syllablePrompt)
                    .damageDealt(damageDealt)
                    .scoringMode(match.getScoringMode().name())
                    .build();
            eventPublisher.publishWordAccepted(wordEvent);
        }

        if (matchFinished) {
            String winner = match.getWinnerName();
            String loser = match.getOpponentOf(winner).getName();
            MatchFinishedEvent finishedEvent = MatchFinishedEvent.builder()
                    .matchId(match.getId())
                    .winnerName(winner)
                    .loserName(loser)
                    .totalTurns(match.getTurnCount())
                    .scoringMode(match.getScoringMode().name())
                    .build();
            eventPublisher.publishMatchFinished(finishedEvent);
        }
    }
}
