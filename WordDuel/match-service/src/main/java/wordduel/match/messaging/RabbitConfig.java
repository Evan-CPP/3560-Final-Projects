package wordduel.match.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import wordduel.events.RabbitConstants;

/**
 * Configures match-service's RabbitMQ topic exchange and JSON serialization.
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange wordDuelExchange() {
        return new TopicExchange(RabbitConstants.EXCHANGE_NAME);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
