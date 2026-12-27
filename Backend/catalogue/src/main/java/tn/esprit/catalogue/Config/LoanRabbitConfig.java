package tn.esprit.catalogue.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoanRabbitConfig {
    public static final String CATALOGUE_LOAN_QUEUE = "catalogueLoanQueue";

    @Bean
    public Queue catalogueLoanQueue() {
        return new Queue(CATALOGUE_LOAN_QUEUE, true);
    }
}