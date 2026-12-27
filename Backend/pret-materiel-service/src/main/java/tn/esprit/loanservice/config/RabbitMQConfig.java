package tn.esprit.loanservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_QUEUE = "exchangeQueue";
    public static final String CATALOGUE_LOAN_QUEUE = "catalogueLoanQueue";

    // Queue pour ExchangeAccepted (consommée par le prêt)
    @Bean
    public Queue exchangeQueue() {
        return new Queue(EXCHANGE_QUEUE, true);
    }

    // Queue pour Catalogue (LoanStarted, LoanReturned)
    @Bean
    public Queue catalogueLoanQueue() {
        return new Queue(CATALOGUE_LOAN_QUEUE, true);
    }
}