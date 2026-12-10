package wordduel.stats.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.RabbitConstants;
import wordduel.events.WordAcceptedEvent;
import wordduel.stats.service.StatsTracker;

/**
 * Listens to RabbitMQ queues asynchronously and updates stats-service's in-memory records.
 */
@Component
public class MatchEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(MatchEventConsumer.class);

    private final StatsTracker statsTracker;

    public MatchEventConsumer(StatsTracker statsTracker) {
        this.statsTracker = statsTracker;
    }

    @RabbitListener(queues = RabbitConstants.WORD_ACCEPTED_QUEUE)
    public void onWordAccepted(WordAcceptedEvent event) {
        log.info("Consumed WordAcceptedEvent: match={}, player={}, word='{}', dmg={}",
                event.getMatchId(), event.getPlayerName(), event.getWord(), event.getDamageDealt());
        statsTracker.recordWordAccepted(event);
    }

    @RabbitListener(queues = RabbitConstants.MATCH_FINISHED_QUEUE)
    public void onMatchFinished(MatchFinishedEvent event) {
        log.info("Consumed MatchFinishedEvent: match={}, winner={}, loser={}",
                event.getMatchId(), event.getWinnerName(), event.getLoserName());
        statsTracker.recordMatchFinished(event);
    }
}
