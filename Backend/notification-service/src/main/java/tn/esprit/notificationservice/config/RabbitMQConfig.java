package tn.esprit.notificationservice.config;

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

    public static final String BADGE_AWARDED_QUEUE = "badge.awarded.queue";
    public static final String REPORT_SUBMITTED_QUEUE = "report.submitted.queue";
    public static final String USER_SUSPENDED_QUEUE = "user.suspended.queue";

    public static final String BADGE_AWARDED_ROUTING_KEY = "moderation.badge.awarded";
    public static final String REPORT_SUBMITTED_ROUTING_KEY = "moderation.report.submitted";
    public static final String USER_SUSPENDED_ROUTING_KEY = "moderation.user.suspended";

    @Bean
    public TopicExchange moderationExchange() {
        return new TopicExchange(MODERATION_EXCHANGE);
    }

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

    @Bean
    public MessageConverter jacksonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(DefaultJackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
