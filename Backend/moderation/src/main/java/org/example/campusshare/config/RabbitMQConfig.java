package org.example.campusshare.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${spring.rabbitmq.host:localhost}")
    private String host;

    @Value("${spring.rabbitmq.port:5672}")
    private int port;

    @Value("${spring.rabbitmq.username:guest}")
    private String username;

    @Value("${spring.rabbitmq.password:guest}")
    private String password;

    // Exchanges
    public static final String MODERATION_EXCHANGE = "moderation.exchange";
    public static final String USER_EXCHANGE = "user.exchange";
    public static final String EXCHANGE_EXCHANGE = "exchange.exchange";

    // Queues - Moderation events (producer)
    public static final String BADGE_AWARDED_QUEUE = "badge.awarded.queue";
    public static final String REPORT_SUBMITTED_QUEUE = "report.submitted.queue";
    public static final String USER_SUSPENDED_QUEUE = "user.suspended.queue";

    // Queues - External events (consumer)
    public static final String USER_REGISTERED_QUEUE = "user.registered.queue";
    public static final String USER_VERIFIED_QUEUE = "user.verified.queue";
    public static final String USER_DELETED_QUEUE = "user.deleted.queue";
    public static final String EXCHANGE_PUBLISHED_QUEUE = "exchange.published.queue";
    public static final String EXCHANGE_CANCELLED_QUEUE = "exchange.cancelled.queue";
    public static final String EXCHANGE_CONFIRMED_QUEUE = "exchange.confirmed.queue";

    // Routing Keys
    public static final String BADGE_AWARDED_ROUTING_KEY = "moderation.badge.awarded";
    public static final String REPORT_SUBMITTED_ROUTING_KEY = "moderation.report.submitted";
    public static final String USER_SUSPENDED_ROUTING_KEY = "moderation.user.suspended";
    public static final String EXCHANGE_CONFIRMED_ROUTING_KEY = "exchange.confirmed";

    // ========== EXCHANGES ==========
    
    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(host, port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        return connectionFactory;
    }

    @Bean
    public TopicExchange moderationExchange() {
        return new TopicExchange(MODERATION_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange exchangeExchange() {
        return new TopicExchange(EXCHANGE_EXCHANGE, true, false);
    }

    // ========== QUEUES - PRODUCER (Moderation publie) ==========
    @Bean
    public Queue badgeAwardedQueue() {
        return new Queue(BADGE_AWARDED_QUEUE, true);
    }

    @Bean
    public Queue reportSubmittedQueue() {
        return new Queue(REPORT_SUBMITTED_QUEUE, true);
    }

    @Bean
    public Queue userSuspendedQueue() {
        return new Queue(USER_SUSPENDED_QUEUE, true);
    }

    // ========== QUEUES - CONSUMER (Moderation écoute) ==========
    @Bean
    public Queue exchangeConfirmedQueue() {
        return new Queue(EXCHANGE_CONFIRMED_QUEUE, true);
    }

    // ========== BINDINGS - PRODUCER ==========
    @Bean
    public Binding badgeAwardedBinding(Queue badgeAwardedQueue, TopicExchange moderationExchange) {
        return BindingBuilder.bind(badgeAwardedQueue)
                .to(moderationExchange)
                .with(BADGE_AWARDED_ROUTING_KEY);
    }

    @Bean
    public Binding reportSubmittedBinding(Queue reportSubmittedQueue, TopicExchange moderationExchange) {
        return BindingBuilder.bind(reportSubmittedQueue)
                .to(moderationExchange)
                .with(REPORT_SUBMITTED_ROUTING_KEY);
    }

    @Bean
    public Binding userSuspendedBinding(Queue userSuspendedQueue, TopicExchange moderationExchange) {
        return BindingBuilder.bind(userSuspendedQueue)
                .to(moderationExchange)
                .with(USER_SUSPENDED_ROUTING_KEY);
    }

    // ========== BINDINGS - CONSUMER ==========
    @Bean
    public Binding exchangeConfirmedBinding(Queue exchangeConfirmedQueue, TopicExchange exchangeExchange) {
        return BindingBuilder.bind(exchangeConfirmedQueue)
                .to(exchangeExchange)
                .with(EXCHANGE_CONFIRMED_ROUTING_KEY);
    }

    // ========== MESSAGE CONVERTER ==========
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }

    /**
     * Initialise les exchanges et queues au démarrage
     */
    @Bean
    public org.springframework.amqp.core.AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        return new org.springframework.amqp.rabbit.core.RabbitAdmin(connectionFactory);
    }
}
