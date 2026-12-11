package tn.esprit.notificationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.notificationservice.entity.Template;
import tn.esprit.notificationservice.enums.NotificationChannel;
import java.util.Optional;

public interface TemplateRepository extends JpaRepository<Template, String> {
    Optional<Template> findByTypeAndChannel(String type, NotificationChannel channel);
}
