package tn.esprit.exchangeservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "exchange_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Reference to the Catalogue service (id only, no foreign key). */
    @Column(nullable = false)
    private String listingId;

    /** References to User/Auth (ids only, no foreign key). */
    @Column(nullable = false)
    private UUID requesterId;

    @Column(nullable = false)
    private UUID providerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExchangeType type;

    private boolean urgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExchangeStatus status;

    private LocalDateTime proposedSlot;

    private int creditAmount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = ExchangeStatus.PENDING;
    }

    public boolean isParticipant(UUID userId) {
        return requesterId.equals(userId) || providerId.equals(userId);
    }

    /** PENDING -> ACCEPTED */
    public void accept() {
        if (status != ExchangeStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING exchange can be accepted (current: " + status + ")");
        }
        status = ExchangeStatus.ACCEPTED;
    }

    /** PENDING or ACCEPTED -> CANCELLED */
    public void cancel() {
        if (status == ExchangeStatus.DONE || status == ExchangeStatus.CANCELLED) {
            throw new IllegalStateException("A " + status + " exchange cannot be cancelled");
        }
        status = ExchangeStatus.CANCELLED;
    }

    /** ACCEPTED -> DONE */
    public void complete() {
        if (status != ExchangeStatus.ACCEPTED) {
            throw new IllegalStateException("Only an ACCEPTED exchange can be completed (current: " + status + ")");
        }
        status = ExchangeStatus.DONE;
    }
}
