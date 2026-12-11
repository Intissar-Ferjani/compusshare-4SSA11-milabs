package org.example.campusshare.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** RabbitMQ wiring for events coming from the Exchange service only. */
@Configuration
public class ExchangeRabbitConfig {

    public static final String EXCHANGE_NAME = "exchange.events";
    public static final String CONFIRMED_QUEUE = "reputation.exchange-confirmed.queue";
    public static final String RK_CONFIRMED = "exchange.confirmed";

    @Bean
    public TopicExchange exchangeEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue reputationExchangeConfirmedQueue() {
        return QueueBuilder.durable(CONFIRMED_QUEUE).build();
    }

    @Bean
    public Binding reputationExchangeConfirmedBinding(Queue reputationExchangeConfirmedQueue,
                                                      TopicExchange exchangeEventsExchange) {
        return BindingBuilder.bind(reputationExchangeConfirmedQueue)
                .to(exchangeEventsExchange)
                .with(RK_CONFIRMED);
    }

    @Bean
    public MessageConverter exchangeJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
