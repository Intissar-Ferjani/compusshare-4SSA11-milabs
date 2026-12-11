package tn.esprit.notificationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {
    public static final String LOAN_QUEUE = "LOANQueue";
    @Bean
    public Queue exchangeQueue() {
        return new Queue(LOAN_QUEUE, true);
    }
}