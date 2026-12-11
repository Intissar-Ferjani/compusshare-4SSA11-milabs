package com.campusshare.user.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String MODERATION_EXCHANGE = "moderation.exchange";
    public static final String USER_SUSPENDED_QUEUE = "user.suspended.queue";
    public static final String USER_SUSPENDED_ROUTING_KEY = "moderation.user.suspended";

    @Bean
    public TopicExchange moderationExchange() {
        return new TopicExchange(MODERATION_EXCHANGE);
    }

    @Bean
    public Queue userSuspendedQueue() {
        return new Queue(USER_SUSPENDED_QUEUE, true);
    }

    @Bean
    public Binding userSuspendedBinding(Queue userSuspendedQueue, TopicExchange moderationExchange) {
        return BindingBuilder.bind(userSuspendedQueue)
                .to(moderationExchange)
                .with(USER_SUSPENDED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(DefaultJackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
