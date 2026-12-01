package tn.esprit.notificationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.notificationservice.entity.TelegramLink;
import java.util.Optional;

public interface TelegramLinkRepository extends JpaRepository<TelegramLink, String> {
    Optional<TelegramLink> findByUserId(String userId);
    boolean existsByUserId(String userId);
    boolean existsByLinkCode(String linkCode);
}
