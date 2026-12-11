package tn.esprit.notificationservice.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.notificationservice.config.ExchangeRabbitConfig;
import tn.esprit.notificationservice.event.ExchangeEvent;

@Service
public class ExchangeConsumer {

    private static final Logger log = LoggerFactory.getLogger(ExchangeConsumer.class);

    @RabbitListener(queues = ExchangeRabbitConfig.REQUESTED_QUEUE)
    public void onExchangeRequested(ExchangeEvent event) {
        log.info("Received ExchangeRequested: {}", event);
        // notificationService.notifyProviderExchangeRequested(event);
    }

    @RabbitListener(queues = ExchangeRabbitConfig.ACCEPTED_QUEUE)
    public void onExchangeAccepted(ExchangeEvent event) {
        log.info("Received ExchangeAccepted: {}", event);
        // notificationService.notifyRequesterExchangeAccepted(event);
    }
}
