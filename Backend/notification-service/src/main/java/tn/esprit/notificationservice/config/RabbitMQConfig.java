package tn.esprit.notificationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Durable queues for non-Exchange events consumed by Notification
 * (User/Auth, Loan, Credits & Payment, Reputation & Moderation).
 * Exchange events remain isolated in ExchangeRabbitConfig.
 */

@Configuration
public class RabbitMQConfig {

    public static final String USER_REGISTERED_QUEUE = "notification.user-registered.queue";
    public static final String LOAN_EVENTS_QUEUE     = "notification.loan-events.queue";
    public static final String PAYMENT_EVENTS_QUEUE  = "notification.payment-events.queue";
    public static final String MODERATION_QUEUE      = "notification.moderation-events.queue";

    @Bean
    public Queue notificationUserRegisteredQueue() {
        return QueueBuilder.durable(USER_REGISTERED_QUEUE).build();
    }

    public static final String LOAN_QUEUE = "LOANQueue";
    @Bean
    public Queue exchangeQueue() {
        return new Queue(LOAN_QUEUE, true);
    }

    @Bean
    public Queue notificationLoanEventsQueue() {
        return QueueBuilder.durable(LOAN_EVENTS_QUEUE).build();
    }

    @Bean
    public Queue notificationPaymentEventsQueue() {
        return QueueBuilder.durable(PAYMENT_EVENTS_QUEUE).build();
    }

    public static final String PAYMENT_QUEUE = "paymentQueue";
    @Bean
    public Queue paymentQueue() {
        return new Queue(PAYMENT_QUEUE, true);
    }

    @Bean
    public Queue notificationModerationEventsQueue() {
        return QueueBuilder.durable(MODERATION_QUEUE).build();
    }
}
