package org.example.campusshare.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.campusshare.config.ExchangeRabbitConfig;
import org.example.campusshare.event.ExchangeEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ExchangeConsumer {

    @RabbitListener(queues = ExchangeRabbitConfig.CONFIRMED_QUEUE)
    public void onExchangeConfirmed(ExchangeEvent event) {
        log.info("Received ExchangeConfirmed: {}", event);
        // reviewService.openReviewWindow(event);
    }
}
