package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.creditpaymentservice.entity.Subscription;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    Optional<Subscription> findByUserId(UUID userId);
}
