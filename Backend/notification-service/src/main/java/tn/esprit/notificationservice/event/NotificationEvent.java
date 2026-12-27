package tn.esprit.notificationservice.event;

import java.time.Instant;

public record NotificationEvent(
        String eventType,
        String userId,
        String content,
        Instant occurredAt
) {}
