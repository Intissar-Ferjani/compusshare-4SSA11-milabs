package tn.esprit.creditpaymentservice.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.creditpaymentservice.config.ExchangeRabbitConfig;
import tn.esprit.creditpaymentservice.event.ExchangeEvent;

@Slf4j
@Service
public class ExchangeConsumer {

    @RabbitListener(queues = ExchangeRabbitConfig.CONFIRMED_QUEUE)
    public void onExchangeConfirmed(ExchangeEvent event) {
        log.info("Received ExchangeConfirmed: {}", event);
        // walletService.transferCredits(event);
    }

    @RabbitListener(queues = ExchangeRabbitConfig.CANCELLED_QUEUE)
    public void onExchangeCancelled(ExchangeEvent event) {
        log.info("Received ExchangeCancelled: {}", event);
        // walletService.releaseHold(event);
    }
}
