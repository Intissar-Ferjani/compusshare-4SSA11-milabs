package tn.esprit.loanservice.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.loanservice.config.ExchangeRabbitConfig;
import tn.esprit.loanservice.event.ExchangeEvent;

@Slf4j
@Service
public class ExchangeConsumer {

    @RabbitListener(queues = ExchangeRabbitConfig.ACCEPTED_QUEUE)
    public void onExchangeAccepted(ExchangeEvent event) {
        log.info("Received {}", event);
        if ("LOAN".equals(event.type())) {
            // loanService.createFromExchange(event);
        }
    }
}