package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.creditpaymentservice.entity.Hold;
import tn.esprit.creditpaymentservice.entity.HoldStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HoldRepository extends MongoRepository<Hold, UUID> {
    Optional<Hold> findByExchangeId(UUID exchangeId);
    boolean existsByExchangeId(UUID exchangeId);
    List<Hold> findByWalletIdAndStatus(UUID walletId, HoldStatus status);

    default int sumAmountByWalletIdAndStatus(UUID walletId, HoldStatus status) {
        return findByWalletIdAndStatus(walletId, status).stream()
                .mapToInt(Hold::getAmount)
                .sum();
    }
}
