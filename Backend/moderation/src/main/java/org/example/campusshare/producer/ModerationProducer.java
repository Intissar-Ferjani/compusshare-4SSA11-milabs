package org.example.campusshare.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campusshare.config.RabbitMQConfig;
import org.example.campusshare.event.BadgeAwardedEvent;
import org.example.campusshare.event.ReportSubmittedEvent;
import org.example.campusshare.event.UserSuspendedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ModerationProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Publie un événement BadgeAwarded vers RabbitMQ.
     * Destinataires : notification-service (notification utilisateur)
     */
    public void publishBadgeAwarded(BadgeAwardedEvent event) {
        log.info("📤 [ASYNC] Publication BadgeAwardedEvent : userId={}, badgeId={}, badgeName={}",
                event.userId(), event.badgeId(), event.badgeName());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.MODERATION_EXCHANGE,
                RabbitMQConfig.BADGE_AWARDED_ROUTING_KEY,
                event
        );
    }

    /**
     * Publie un événement ReportSubmitted vers RabbitMQ.
     * Destinataires : notification-service (alerte admin)
     */
    public void publishReportSubmitted(ReportSubmittedEvent event) {
        log.info("📤 [ASYNC] Publication ReportSubmittedEvent : reportId={}, targetType={}, targetId={}",
                event.reportId(), event.targetType(), event.targetId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.MODERATION_EXCHANGE,
                RabbitMQConfig.REPORT_SUBMITTED_ROUTING_KEY,
                event
        );
    }

    /**
     * Publie un événement UserSuspended vers RabbitMQ.
     * Destinataires : user-service (désactivation compte), notification-service
     */
    public void publishUserSuspended(UserSuspendedEvent event) {
        log.info("📤 [ASYNC] Publication UserSuspendedEvent : userId={}, reportId={}, reason={}",
                event.userId(), event.reportId(), event.reason());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.MODERATION_EXCHANGE,
                RabbitMQConfig.USER_SUSPENDED_ROUTING_KEY,
                event
        );
    }
}
