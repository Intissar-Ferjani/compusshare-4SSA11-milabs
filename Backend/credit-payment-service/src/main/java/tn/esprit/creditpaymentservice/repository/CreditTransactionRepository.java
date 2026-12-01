package tn.esprit.creditpaymentservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.creditpaymentservice.entity.CreditTransaction;
import tn.esprit.creditpaymentservice.entity.TransactionType;

import java.util.List;
import java.util.UUID;

public interface CreditTransactionRepository extends MongoRepository<CreditTransaction, UUID> {
    List<CreditTransaction> findByWalletIdOrderByCreatedAtDesc(UUID walletId);
    List<CreditTransaction> findByWalletIdAndTypeOrderByCreatedAtDesc(UUID walletId, TransactionType type);
}
