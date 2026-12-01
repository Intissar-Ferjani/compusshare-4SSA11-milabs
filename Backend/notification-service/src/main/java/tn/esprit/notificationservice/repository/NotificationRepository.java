package tn.esprit.notificationservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.notificationservice.entity.Notification;
import tn.esprit.notificationservice.enums.NotificationStatus;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    Page<Notification> findByUserId(String userId, Pageable pageable);
    Page<Notification> findByUserIdAndStatus(String userId, NotificationStatus status, Pageable pageable);
    long countByUserIdAndStatus(String userId, NotificationStatus status);
}
