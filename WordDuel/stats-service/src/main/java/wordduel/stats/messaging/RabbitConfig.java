package wordduel.stats.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import wordduel.events.RabbitConstants;

/**
 * Declares stats-service's RabbitMQ queues, binds them to the shared topic exchange,
 * and configures JSON deserialization for incoming events.
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange wordDuelExchange() {
        return new TopicExchange(RabbitConstants.EXCHANGE_NAME);
    }

    @Bean
    public Queue wordAcceptedQueue() {
        return new Queue(RabbitConstants.WORD_ACCEPTED_QUEUE, true);
    }

    @Bean
    public Queue matchFinishedQueue() {
        return new Queue(RabbitConstants.MATCH_FINISHED_QUEUE, true);
    }

    @Bean
    public Binding wordAcceptedBinding(Queue wordAcceptedQueue, TopicExchange wordDuelExchange) {
        return BindingBuilder.bind(wordAcceptedQueue)
                .to(wordDuelExchange)
                .with(RabbitConstants.WORD_ACCEPTED_ROUTING_KEY);
    }

    @Bean
    public Binding matchFinishedBinding(Queue matchFinishedQueue, TopicExchange wordDuelExchange) {
        return BindingBuilder.bind(matchFinishedQueue)
                .to(wordDuelExchange)
                .with(RabbitConstants.MATCH_FINISHED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
