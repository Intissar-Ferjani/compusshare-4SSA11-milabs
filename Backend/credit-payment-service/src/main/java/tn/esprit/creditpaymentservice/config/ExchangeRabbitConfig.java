package tn.esprit.creditpaymentservice.config;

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
    public static final String CONFIRMED_QUEUE = "credit.exchange-confirmed.queue";
    public static final String CANCELLED_QUEUE = "credit.exchange-cancelled.queue";
    public static final String RK_CONFIRMED = "exchange.confirmed";
    public static final String RK_CANCELLED = "exchange.cancelled";

    @Bean
    public TopicExchange exchangeEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue creditExchangeConfirmedQueue() {
        return QueueBuilder.durable(CONFIRMED_QUEUE).build();
    }

    @Bean
    public Queue creditExchangeCancelledQueue() {
        return QueueBuilder.durable(CANCELLED_QUEUE).build();
    }

    @Bean
    public Binding creditExchangeConfirmedBinding(Queue creditExchangeConfirmedQueue,
                                                  TopicExchange exchangeEventsExchange) {
        return BindingBuilder.bind(creditExchangeConfirmedQueue)
                .to(exchangeEventsExchange)
                .with(RK_CONFIRMED);
    }

    @Bean
    public Binding creditExchangeCancelledBinding(Queue creditExchangeCancelledQueue,
                                                  TopicExchange exchangeEventsExchange) {
        return BindingBuilder.bind(creditExchangeCancelledQueue)
                .to(exchangeEventsExchange)
                .with(RK_CANCELLED);
    }

    @Bean
    public MessageConverter exchangeJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
