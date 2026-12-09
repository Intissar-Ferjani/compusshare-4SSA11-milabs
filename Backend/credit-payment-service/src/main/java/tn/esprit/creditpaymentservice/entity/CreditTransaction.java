package tn.esprit.creditpaymentservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

/** Credit transaction document stored in MongoDB. */
@Document(collection = "credit_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditTransaction {

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    private UUID walletId;

    private int amount;

    private TransactionType type;

    private UUID exchangeId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
