package com.campusshare.user.consumer;

import com.campusshare.user.config.RabbitMQConfig;
import com.campusshare.user.dto.UserSuspendedEventDto;
import com.campusshare.user.entity.User;
import com.campusshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ModerationEventsConsumer {

    private final UserRepository userRepository;

    /**
     * Consomme UserSuspendedEvent depuis RabbitMQ et désactive le compte utilisateur de façon idempotente.
     */
    @RabbitListener(queues = RabbitMQConfig.USER_SUSPENDED_QUEUE)
    @Transactional
    public void handleUserSuspended(UserSuspendedEventDto event) {
        if (event == null || event.userId() == null) {
            log.warn("Événement UserSuspended invalide reçu : {}", event);
            return;
        }

        log.info("[ASYNC] Réception UserSuspendedEvent : userId={}, reportId={}, reason={}",
                event.userId(), event.reportId(), event.reason());

        userRepository.findById(event.userId()).ifPresentOrElse(user -> {
            if (!user.isActive()) {
                log.info("Utilisateur id={} déjà désactivé (événement dupliqué ignoré).", event.userId());
                return;
            }
            deactivateUser(user, event.reason());
        }, () -> log.warn("Utilisateur id={} introuvable lors du traitement de UserSuspendedEvent.", event.userId()));
    }

    private void deactivateUser(User user, String reason) {
        user.setActive(false);
        userRepository.save(user);
        log.info("Compte utilisateur id={} désactivé via RabbitMQ (raison: {}).", user.getId(), reason);
    }
}
