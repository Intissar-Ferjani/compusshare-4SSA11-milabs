package tn.esprit.creditpaymentservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

/** Hold document stored in MongoDB. */
@Document(collection = "holds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hold {

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    @Indexed(unique = true)
    private UUID exchangeId;

    private UUID walletId;

    private int amount;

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
