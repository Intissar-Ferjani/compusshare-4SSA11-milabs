package com.campusshare.user.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Même convention que exchange-service : un exchange "topic" par service producteur. */
@Configuration
public class RabbitConfig {

    // Publié par user-service
    public static final String USER_EXCHANGE = "user.events";
    public static final String RK_REGISTERED = "user.registered";
    public static final String RK_VERIFIED = "user.verified";

    // Publié par moderation
    public static final String MODERATION_EXCHANGE = "moderation.events";
    public static final String RK_SUSPENDED = "user.suspended";
    public static final String SUSPENDED_QUEUE = "user.user-suspended.queue";
    public static final String SUSPENDED_DEAD_LETTER_QUEUE = "user.user-suspended.dlq";

    @Bean
    public TopicExchange userEventsExchange() {
        return new TopicExchange(USER_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange moderationEventsExchange() {
        return new TopicExchange(MODERATION_EXCHANGE, true, false);
    }

    @Bean
    public Queue userSuspendedQueue() {
        return QueueBuilder.durable(SUSPENDED_QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(SUSPENDED_DEAD_LETTER_QUEUE)
                .build();
    }

    /** Garde les suspensions qui n'ont pas pu être appliquées. */
    @Bean
    public Queue userSuspendedDeadLetterQueue() {
        return QueueBuilder.durable(SUSPENDED_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding userSuspendedBinding(Queue userSuspendedQueue, TopicExchange moderationEventsExchange) {
        return BindingBuilder.bind(userSuspendedQueue).to(moderationEventsExchange).with(RK_SUSPENDED);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
