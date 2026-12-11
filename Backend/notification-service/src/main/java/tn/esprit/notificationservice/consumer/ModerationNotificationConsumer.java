package tn.esprit.notificationservice.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.esprit.notificationservice.config.RabbitMQConfig;
import tn.esprit.notificationservice.dto.BadgeAwardedEventDto;
import tn.esprit.notificationservice.dto.CreateNotificationRequest;
import tn.esprit.notificationservice.dto.ReportSubmittedEventDto;
import tn.esprit.notificationservice.dto.UserSuspendedEventDto;
import tn.esprit.notificationservice.enums.NotificationChannel;
import tn.esprit.notificationservice.service.NotificationService;

@Component
public class ModerationNotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(ModerationNotificationConsumer.class);

    private final NotificationService notificationService;

    @Value("${campusshare.moderation.default-admin-id:1}")
    private String defaultAdminId;

    public ModerationNotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.BADGE_AWARDED_QUEUE)
    public void handleBadgeAwarded(BadgeAwardedEventDto event) {
        if (event == null || event.userId() == null) {
            log.warn("Événement BadgeAwarded invalide reçu : {}", event);
            return;
        }
        String badgeName = (event.badgeName() != null && !event.badgeName().isBlank())
                ? event.badgeName()
                : "Badge #" + event.badgeId();
        createPushNotification(
                String.valueOf(event.userId()),
                "BADGE_AWARDED",
                "Félicitations ! Vous avez obtenu le badge : " + badgeName
        );
    }

    @RabbitListener(queues = RabbitMQConfig.REPORT_SUBMITTED_QUEUE)
    public void handleReportSubmitted(ReportSubmittedEventDto event) {
        if (event == null || event.reportId() == null) {
            log.warn("Événement ReportSubmitted invalide reçu : {}", event);
            return;
        }
        String adminId = (defaultAdminId != null && !defaultAdminId.isBlank()) ? defaultAdminId : "1";
        String reason = event.reason() != null ? event.reason() : "Signalement soumis";
        createPushNotification(
                adminId,
                "REPORT_SUBMITTED",
                "Nouveau signalement #" + event.reportId() + " (" + event.targetType()
                        + " id=" + event.targetId() + ") : " + reason
        );
    }

    @RabbitListener(queues = RabbitMQConfig.USER_SUSPENDED_QUEUE)
    public void handleUserSuspended(UserSuspendedEventDto event) {
        if (event == null || event.userId() == null) {
            log.warn("Événement UserSuspended invalide reçu : {}", event);
            return;
        }
        String reason = (event.reason() != null && !event.reason().isBlank())
                ? event.reason()
                : "Décision de la modération";
        createPushNotification(
                String.valueOf(event.userId()),
                "USER_SUSPENDED",
                "Votre compte a été suspendu par la modération. Raison : " + reason
        );
    }

    private void createPushNotification(String userId, String type, String content) {
        notificationService.create(new CreateNotificationRequest(userId, NotificationChannel.PUSH, type, content));
        log.info("[ASYNC] Notification créée depuis RabbitMQ (userId={}, type={})", userId, type);
    }
}
