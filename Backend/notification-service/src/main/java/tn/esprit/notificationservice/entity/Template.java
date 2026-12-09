package tn.esprit.notificationservice.entity;

import jakarta.persistence.*;
import tn.esprit.notificationservice.enums.NotificationChannel;
import java.util.UUID;

@Entity
@Table(name = "notification_templates", uniqueConstraints = @UniqueConstraint(columnNames = {"type", "channel"}))
public class Template {
    @Id @Column(length = 36, nullable = false, updatable = false) private String id;
    @Column(nullable = false, length = 100) private String type;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private NotificationChannel channel;
    @Column(length = 200) private String subject;
    @Column(nullable = false, columnDefinition = "TEXT") private String body;
    protected Template() {}
    public Template(String type, NotificationChannel channel, String subject, String body) {
        this.id = UUID.randomUUID().toString(); this.type = type; this.channel = channel; this.subject = subject; this.body = body;
    }
    @PrePersist void prePersist() { if (id == null) id = UUID.randomUUID().toString(); }
    public String getId() { return id; }
    public String getType() { return type; }
    public NotificationChannel getChannel() { return channel; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
}
