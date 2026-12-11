package tn.esprit.notificationservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.notificationservice.config.RabbitMQConsumerConfig;

@Component
public class UserRegisteredConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredConsumer.class);

    @RabbitListener(queues = RabbitMQConsumerConfig.QUEUE_NAME)
    public void handleUserRegistered(UserRegisteredEventDto event) {
        log.info("\n============================================================");
        log.info("       CAMPUSSHARE - RABBITMQ CONSUMER");
        log.info("============================================================");
        log.info("[CONSUMER] SERVICE       : NOTIFICATION-SERVICE");
        log.info("[CONSUMER] EVENT         : user.registered");
        log.info("[CONSUMER] STATUS        : MESSAGE RECEIVED");
        log.info("[CONSUMER] USER ID       : {}", event.getUserId());
        log.info("[CONSUMER] EMAIL         : {}", event.getEmail());
        log.info("[CONSUMER] OCCURRED AT   : {}", event.getOccurredAt());
        log.info("");
        log.info("**********************************************************");
        log.info("       🎉 BIENVENUE SUR CAMPUSSHARE ! 🎉");
        log.info("**********************************************************");
        log.info("       Votre inscription a été enregistrée avec succès.");
        log.info("       Vous pouvez maintenant profiter de nos services.");
        log.info("**********************************************************");
        log.info("");
        log.info("[CONSUMER] PROCESSING    : SUCCESS");
        log.info("============================================================\n");
    }
}
