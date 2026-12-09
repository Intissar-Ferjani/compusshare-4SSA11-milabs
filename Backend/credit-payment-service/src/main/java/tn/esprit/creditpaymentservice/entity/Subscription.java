package tn.esprit.creditpaymentservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

/** Subscription document stored in MongoDB. */
@Document(collection = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    @Indexed(unique = true)
    private UUID userId;

    @Builder.Default
    private SubscriptionPlan plan = SubscriptionPlan.FREE;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    public void activatePremium(LocalDateTime now) {
        this.plan = SubscriptionPlan.PREMIUM;
        this.startDate = now;
        this.endDate = now.plusMonths(1);
        this.status = SubscriptionStatus.ACTIVE;
    }
}
