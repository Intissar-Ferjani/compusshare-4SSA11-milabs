package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.creditpaymentservice.entity.Wallet;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Optional<Wallet> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}
