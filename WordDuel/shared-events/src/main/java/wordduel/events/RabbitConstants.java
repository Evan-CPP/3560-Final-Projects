package wordduel.events;

/**
 * Shared RabbitMQ topology names used by both match-service (publisher)
 * and stats-service (consumer) so routing keys and queues never drift out of sync.
 */
public final class RabbitConstants {

    public static final String EXCHANGE_NAME = "wordduel.events";

    public static final String WORD_ACCEPTED_QUEUE = "wordduel.stats.word-accepted";
    public static final String MATCH_FINISHED_QUEUE = "wordduel.stats.match-finished";

    public static final String WORD_ACCEPTED_ROUTING_KEY = "match.word.accepted";
    public static final String MATCH_FINISHED_ROUTING_KEY = "match.finished";

    private RabbitConstants() {
        // Utility class; not meant to be instantiated.
    }
}
