package tn.esprit.exchangeservice.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExchangeRabbitConfig {

    public static final String EXCHANGE_NAME = "exchange.events";

    public static final String RK_REQUESTED = "exchange.requested";
    public static final String RK_ACCEPTED  = "exchange.accepted";
    public static final String RK_CONFIRMED = "exchange.confirmed";
    public static final String RK_CANCELLED = "exchange.cancelled";

    @Bean
    public TopicExchange exchangeEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false); // durable, no auto-delete
    }

    // Sends/reads JSON instead of Java serialization; Spring Boot wires it
    // automatically into RabbitTemplate and @RabbitListener.
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}