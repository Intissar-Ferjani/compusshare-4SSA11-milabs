package tn.esprit.creditpaymentservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "holds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hold {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID exchangeId;

    @Column(nullable = false)
    private UUID walletId;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private HoldStatus status = HoldStatus.HELD;

    public void transfer() {
        if (status != HoldStatus.HELD) {
            throw new IllegalStateException("Hold cannot be transferred from status " + status);
        }
        this.status = HoldStatus.TRANSFERRED;
    }

    public void release() {
        if (status != HoldStatus.HELD) {
            throw new IllegalStateException("Hold cannot be released from status " + status);
        }
        this.status = HoldStatus.RELEASED;
    }
}
