package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.creditpaymentservice.entity.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByStripeRef(String stripeRef);
}
