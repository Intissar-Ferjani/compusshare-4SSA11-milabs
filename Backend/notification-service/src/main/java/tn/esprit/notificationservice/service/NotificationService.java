package tn.esprit.notificationservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.notificationservice.client.UserClient;
import tn.esprit.notificationservice.dto.CreateNotificationRequest;
import tn.esprit.notificationservice.entity.Notification;
import tn.esprit.notificationservice.enums.NotificationStatus;
import tn.esprit.notificationservice.exception.ForbiddenException;
import tn.esprit.notificationservice.exception.ResourceNotFoundException;
import tn.esprit.notificationservice.repository.NotificationRepository;

@Service
public class NotificationService {
    private final NotificationRepository repository;
    private final UserClient userClient;

    public NotificationService(NotificationRepository repository, UserClient userClient) {
        this.repository = repository;
        this.userClient = userClient;
    }

    public String resolveRecipientEmail(String userId) {
        return userClient.getUserById(userId).email();
    }

    public Notification create(CreateNotificationRequest request) {
        // Endpoint REST technique ajouté pour permettre aux autres services de créer une notification sans RabbitMQ.
        return repository.save(new Notification(request.userId(), request.channel(), request.type(), request.content()));
    }
    public Page<Notification> myNotifications(String userId, NotificationStatus status, Pageable pageable) {
        return status == null ? repository.findByUserId(userId, pageable) : repository.findByUserIdAndStatus(userId, status, pageable);
    }
    public Notification getForUser(String id, String userId) {
        Notification notification = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Notification introuvable : " + id));
        if (!notification.getUserId().equals(userId)) throw new ForbiddenException("Cette notification ne vous appartient pas.");
        return notification;
    }
    @Transactional
    public Notification markRead(String id, String userId) {
        Notification notification = getForUser(id, userId);
        notification.setStatus(NotificationStatus.READ);
        return repository.save(notification);
    }
    @Transactional
    public int markAllRead(String userId) {
        var notifications = repository.findByUserId(userId, Pageable.unpaged()).getContent();
        int count = 0;
        for (Notification n : notifications) {
            if (n.getStatus() != NotificationStatus.READ) { n.setStatus(NotificationStatus.READ); count++; }
        }
        repository.saveAll(notifications);
        return count;
    }
}
