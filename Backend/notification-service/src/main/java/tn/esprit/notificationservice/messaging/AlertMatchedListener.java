package tn.esprit.notificationservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.notificationservice.config.RabbitConfig;
import tn.esprit.notificationservice.dto.CreateNotificationRequest;
import tn.esprit.notificationservice.enums.NotificationChannel;
import tn.esprit.notificationservice.event.AlertMatchedEvent;
import tn.esprit.notificationservice.service.NotificationService;

@Component
public class AlertMatchedListener {

    private static final Logger log = LoggerFactory.getLogger(AlertMatchedListener.class);

    private final NotificationService notificationService;

    public AlertMatchedListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** AlertMatched (Catalogue) -> prévenir l'utilisateur qu'une nouvelle offre correspond à son alerte. */
    @RabbitListener(queues = RabbitConfig.QUEUE_ALERT_MATCHED)
    public void onAlertMatched(AlertMatchedEvent event) {
        log.info("AlertMatched reçu : {}", event);
        if (event == null || event.userId() == null || event.userId().isBlank()) {
            log.warn("Événement ignoré : userId manquant");
            return;
        }
        String title = event.listingTitle() != null ? event.listingTitle() : "une nouvelle annonce";
        notificationService.create(new CreateNotificationRequest(
                event.userId(),
                NotificationChannel.PUSH,
                "ALERT_MATCHED",
                "Nouvelle offre qui correspond à ton alerte : " + title));
    }
}
