package tn.esprit.exchangeservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "confirmations")
@Getter
@Setter
@NoArgsConstructor
public class Confirmation {

    /** The id of a Confirmation is the id of its exchange. */
    @Id
    @Column(name = "exchange_id")
    private UUID exchangeId;

    private boolean requesterConfirmed;

    private boolean providerConfirmed;

    public Confirmation(UUID exchangeId) {
        this.exchangeId = exchangeId;
    }

    public void confirm(UUID userId, UUID requesterId, UUID providerId) {
        if (userId.equals(requesterId)) {
            requesterConfirmed = true;
        } else if (userId.equals(providerId)) {
            providerConfirmed = true;
        } else {
            throw new IllegalArgumentException("User is not a participant of this exchange");
        }
    }

    public boolean isComplete() {
        return requesterConfirmed && providerConfirmed;
    }
}
