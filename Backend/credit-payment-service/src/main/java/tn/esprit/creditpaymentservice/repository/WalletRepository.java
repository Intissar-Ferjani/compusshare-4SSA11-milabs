package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.creditpaymentservice.entity.Wallet;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends MongoRepository<Wallet, UUID> {
    Optional<Wallet> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}
