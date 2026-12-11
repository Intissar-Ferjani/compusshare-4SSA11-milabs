package tn.esprit.notificationservice.config;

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
    public static final String REQUESTED_QUEUE = "notification.exchange-requested.queue";
    public static final String ACCEPTED_QUEUE  = "notification.exchange-accepted.queue";
    public static final String RK_REQUESTED = "exchange.requested";
    public static final String RK_ACCEPTED  = "exchange.accepted";

    @Bean
    public TopicExchange exchangeEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue notificationExchangeRequestedQueue() {
        return QueueBuilder.durable(REQUESTED_QUEUE).build();
    }

    @Bean
    public Queue notificationExchangeAcceptedQueue() {
        return QueueBuilder.durable(ACCEPTED_QUEUE).build();
    }

    @Bean
    public Binding notificationExchangeRequestedBinding(Queue notificationExchangeRequestedQueue,
                                                        TopicExchange exchangeEventsExchange) {
        return BindingBuilder.bind(notificationExchangeRequestedQueue)
                .to(exchangeEventsExchange)
                .with(RK_REQUESTED);
    }

    @Bean
    public Binding notificationExchangeAcceptedBinding(Queue notificationExchangeAcceptedQueue,
                                                       TopicExchange exchangeEventsExchange) {
        return BindingBuilder.bind(notificationExchangeAcceptedQueue)
                .to(exchangeEventsExchange)
                .with(RK_ACCEPTED);
    }

    @Bean
    public MessageConverter exchangeJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
