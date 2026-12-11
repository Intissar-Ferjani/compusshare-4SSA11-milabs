package tn.esprit.notificationservice.dto;

import tn.esprit.notificationservice.entity.Notification;
import tn.esprit.notificationservice.enums.NotificationChannel;
import tn.esprit.notificationservice.enums.NotificationStatus;
import java.time.LocalDateTime;

public record NotificationResponse(String id, String userId, NotificationChannel channel, String type,
                                   String content, NotificationStatus status, LocalDateTime createdAt) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getUserId(), n.getChannel(), n.getType(), n.getContent(), n.getStatus(), n.getCreatedAt());
    }
}
