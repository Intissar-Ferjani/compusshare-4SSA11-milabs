package tn.esprit.creditpaymentservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.UUID;

/** Payment document stored in MongoDB. */
@Document(collection = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    private UUID userId;

    private BigDecimal amountTnd;

    private BigDecimal commissionTnd;

    private PaymentPurpose purpose;

    @Indexed(unique = true)
    private String stripeRef;

    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;
}
