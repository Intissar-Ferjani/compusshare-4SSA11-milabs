package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.creditpaymentservice.entity.Subscription;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends MongoRepository<Subscription, UUID> {
    Optional<Subscription> findByUserId(UUID userId);
}
