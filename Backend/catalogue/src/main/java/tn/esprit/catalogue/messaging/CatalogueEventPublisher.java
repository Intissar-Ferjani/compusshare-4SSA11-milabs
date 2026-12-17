package tn.esprit.catalogue.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.catalogue.config.RabbitConfig;
import tn.esprit.catalogue.event.AlertMatchedEvent;
import tn.esprit.catalogue.event.ListingCreatedEvent;

@Component
public class CatalogueEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CatalogueEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public CatalogueEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishListingCreated(ListingCreatedEvent event) {
        send(RabbitConfig.RK_LISTING_CREATED, event);
    }

    public void publishAlertMatched(AlertMatchedEvent event) {
        send(RabbitConfig.RK_ALERT_MATCHED, event);
    }

    // Une panne RabbitMQ ne doit pas empêcher de créer une annonce.
    private void send(String routingKey, Object event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey, event);
            log.info("Événement publié [{}] : {}", routingKey, event);
        } catch (Exception e) {
            log.error("Échec de publication [{}] : {}", routingKey, e.getMessage());
        }
    }
}
