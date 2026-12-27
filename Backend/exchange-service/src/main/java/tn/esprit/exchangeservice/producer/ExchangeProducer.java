package tn.esprit.exchangeservice.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tn.esprit.exchangeservice.config.ExchangeRabbitConfig;
import tn.esprit.exchangeservice.entity.ExchangeRequest;
import tn.esprit.exchangeservice.event.ExchangeEvent;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publishRequested(ExchangeRequest e) { publish("EXCHANGE_REQUESTED", ExchangeRabbitConfig.RK_REQUESTED, e); }
    public void publishAccepted(ExchangeRequest e)  { publish("EXCHANGE_ACCEPTED",  ExchangeRabbitConfig.RK_ACCEPTED,  e); }
    public void publishConfirmed(ExchangeRequest e) { publish("EXCHANGE_CONFIRMED", ExchangeRabbitConfig.RK_CONFIRMED, e); }
    public void publishCancelled(ExchangeRequest e) { publish("EXCHANGE_CANCELLED", ExchangeRabbitConfig.RK_CANCELLED, e); }

    private void publish(String eventType, String routingKey, ExchangeRequest e) {
        ExchangeEvent event = new ExchangeEvent(
                eventType, e.getId(), e.getListingId(), e.getRequesterId(), e.getProviderId(),
                e.getType().name(), e.getCreditAmount(), Instant.now());

        Runnable send = () -> {
            rabbitTemplate.convertAndSend(ExchangeRabbitConfig.EXCHANGE_NAME, routingKey, event);
            log.info("Published {} -> {} : {}", eventType, routingKey, event);
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { send.run(); }
            });
        } else {
            send.run();
        }
    public ExchangeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend("exchangeQueue", message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}