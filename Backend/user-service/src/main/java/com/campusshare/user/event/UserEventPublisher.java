package com.campusshare.user.event;

import com.campusshare.user.config.RabbitConfig;
import com.campusshare.user.entity.Profile;
import com.campusshare.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;

/** Prévient les autres services, une fois le compte réellement enregistré en base. */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishRegistered(User user) {
        publish("USER_REGISTERED", RabbitConfig.RK_REGISTERED, user);
    }

    public void publishVerified(User user) {
        publish("USER_VERIFIED", RabbitConfig.RK_VERIFIED, user);
    }

    private void publish(String eventType, String routingKey, User user) {
        Profile profile = user.getProfile();
        UserEvent event = new UserEvent(
                eventType,
                user.getId(),
                user.getEmail(),
                profile == null ? null : profile.getFirstName(),
                profile == null ? null : profile.getLastName(),
                Instant.now());

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(routingKey, event);
                }
            });
        } else {
            send(routingKey, event);
        }
    }

    private void send(String routingKey, UserEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.USER_EXCHANGE, routingKey, event);
            log.info("Événement {} publié pour {}", event.eventType(), event.userId());
        } catch (AmqpException ex) {
            // Le compte est déjà enregistré : l'utilisateur ne doit pas recevoir d'erreur.
            log.error("Événement {} perdu pour {}", event.eventType(), event.userId(), ex);
        }
    }
}
