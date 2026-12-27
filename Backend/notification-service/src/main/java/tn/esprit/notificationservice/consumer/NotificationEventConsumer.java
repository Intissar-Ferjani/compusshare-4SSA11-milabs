package tn.esprit.notificationservice.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.notificationservice.config.RabbitMQConfig;
import tn.esprit.notificationservice.dto.CreateNotificationRequest;
import tn.esprit.notificationservice.enums.NotificationChannel;
import tn.esprit.notificationservice.event.NotificationEvent;
import tn.esprit.notificationservice.service.NotificationService;

@Service
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationService notificationService;

    public NotificationEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_REGISTERED_QUEUE)
    public void onUserRegistered(NotificationEvent event) {
        handleEvent("User/Auth", event);
    }

    @RabbitListener(queues = RabbitMQConfig.LOAN_EVENTS_QUEUE)
    public void onLoanEvent(NotificationEvent event) {
        handleEvent("Loan", event);
    }

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_EVENTS_QUEUE)
    public void onPaymentEvent(NotificationEvent event) {
        handleEvent("Payment", event);
    }

    @RabbitListener(queues = RabbitMQConfig.MODERATION_QUEUE)
    public void onModerationEvent(NotificationEvent event) {
        handleEvent("Moderation", event);
    }

    private void handleEvent(String source, NotificationEvent event) {
        log.info("Received {} event: {}", source, event);
        if (event.userId() != null && !event.userId().isBlank() && event.content() != null && !event.content().isBlank()) {
            String type = (event.eventType() != null && !event.eventType().isBlank()) ? event.eventType() : source.toUpperCase();
            notificationService.create(new CreateNotificationRequest(
                    event.userId(), NotificationChannel.EMAIL, type, event.content()));
        }
    }
}
