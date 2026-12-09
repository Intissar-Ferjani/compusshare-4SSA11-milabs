package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.creditpaymentservice.entity.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends MongoRepository<Payment, UUID> {
    Optional<Payment> findByStripeRef(String stripeRef);
}
