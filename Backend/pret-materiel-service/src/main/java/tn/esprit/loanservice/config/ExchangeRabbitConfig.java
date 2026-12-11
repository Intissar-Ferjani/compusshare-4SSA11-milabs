package tn.esprit.loanservice.config;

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

    public static final String EXCHANGE_NAME = "exchange.events";   // owned by Échange
    public static final String ACCEPTED_QUEUE = "loan.exchange-accepted.queue";
    public static final String RK_ACCEPTED = "exchange.accepted";

    @Bean
    public TopicExchange exchangeEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false); // must match Échange exactly
    }

    @Bean
    public Queue loanExchangeAcceptedQueue() {
        return QueueBuilder.durable(ACCEPTED_QUEUE).build();
    }

    @Bean
    public Binding loanExchangeAcceptedBinding(Queue loanExchangeAcceptedQueue,
                                               TopicExchange exchangeEventsExchange) {
        return BindingBuilder.bind(loanExchangeAcceptedQueue)
                .to(exchangeEventsExchange)
                .with(RK_ACCEPTED);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}