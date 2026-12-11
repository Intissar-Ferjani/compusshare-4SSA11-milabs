package tn.esprit.notificationservice.entity;

import jakarta.persistence.*;
import tn.esprit.notificationservice.enums.NotificationChannel;
import tn.esprit.notificationservice.enums.NotificationStatus;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_user", columnList = "user_id"),
        @Index(name = "idx_notification_status", columnList = "status")
})
public class Notification {
    @Id @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private NotificationChannel channel;
    @Column(nullable = false, length = 100)
    private String type;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private NotificationStatus status;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Notification() {}
    public Notification(String userId, NotificationChannel channel, String type, String content) {
        this.id = UUID.randomUUID().toString(); this.userId = userId; this.channel = channel;
        this.type = type; this.content = content; this.status = NotificationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
    @PrePersist void prePersist() { if (id == null) id = UUID.randomUUID().toString(); if (createdAt == null) createdAt = LocalDateTime.now(); if (status == null) status = NotificationStatus.PENDING; }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public NotificationChannel getChannel() { return channel; }
    public String getType() { return type; }
    public String getContent() { return content; }
    public NotificationStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(NotificationStatus status) { this.status = status; }
}
