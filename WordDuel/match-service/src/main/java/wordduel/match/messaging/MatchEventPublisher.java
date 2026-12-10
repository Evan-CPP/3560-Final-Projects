package wordduel.match.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import wordduel.events.MatchFinishedEvent;
import wordduel.events.RabbitConstants;
import wordduel.events.WordAcceptedEvent;

/**
 * Publishes gameplay events asynchronously to RabbitMQ so stats-service
 * can process analytics without slowing down live turns.
 */
@Component
public class MatchEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MatchEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public MatchEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishWordAccepted(WordAcceptedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitConstants.EXCHANGE_NAME,
                RabbitConstants.WORD_ACCEPTED_ROUTING_KEY,
                event
        );
        log.info("Published WordAcceptedEvent: match={}, player={}, word='{}', dmg={}",
                event.getMatchId(), event.getPlayerName(), event.getWord(), event.getDamageDealt());
    }

    public void publishMatchFinished(MatchFinishedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitConstants.EXCHANGE_NAME,
                RabbitConstants.MATCH_FINISHED_ROUTING_KEY,
                event
        );
        log.info("Published MatchFinishedEvent: match={}, winner={}, loser={}, turns={}",
                event.getMatchId(), event.getWinnerName(), event.getLoserName(), event.getTotalTurns());
    }
}
