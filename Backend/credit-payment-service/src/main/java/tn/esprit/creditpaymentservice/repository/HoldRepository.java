package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.creditpaymentservice.entity.Hold;
import tn.esprit.creditpaymentservice.entity.HoldStatus;

import java.util.Optional;
import java.util.UUID;

public interface HoldRepository extends JpaRepository<Hold, UUID> {
    Optional<Hold> findByExchangeId(UUID exchangeId);
    boolean existsByExchangeId(UUID exchangeId);

    @Query("SELECT COALESCE(SUM(h.amount), 0) FROM Hold h WHERE h.walletId = :walletId AND h.status = :status")
    int sumAmountByWalletIdAndStatus(@Param("walletId") UUID walletId, @Param("status") HoldStatus status);
}
