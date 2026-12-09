package tn.esprit.notificationservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "telegram_links", uniqueConstraints = {
        @UniqueConstraint(name = "uk_telegram_user", columnNames = "user_id"),
        @UniqueConstraint(name = "uk_telegram_code", columnNames = "link_code")
})
public class TelegramLink {
    @Id @Column(length = 36, nullable = false, updatable = false) private String id;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "chat_id", length = 100) private String chatId;
    @Column(name = "link_code", nullable = false, length = 20) private String linkCode;
    @Column(nullable = false) private LocalDateTime createdAt;
    protected TelegramLink() {}
    public TelegramLink(String userId, String linkCode) { this.id=UUID.randomUUID().toString(); this.userId=userId; this.linkCode=linkCode; this.createdAt=LocalDateTime.now(); }
    @PrePersist void prePersist() { if(id==null) id=UUID.randomUUID().toString(); if(createdAt==null) createdAt=LocalDateTime.now(); }
    public String getId(){return id;} public String getUserId(){return userId;} public String getChatId(){return chatId;}
    public String getLinkCode(){return linkCode;} public LocalDateTime getCreatedAt(){return createdAt;}
}
