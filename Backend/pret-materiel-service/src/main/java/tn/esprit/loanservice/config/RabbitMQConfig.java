package tn.esprit.loanservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_QUEUE = "exchangeQueue";
    @Bean
    public Queue exchangeQueue() {
        return new Queue(EXCHANGE_QUEUE, true);
    }
}
