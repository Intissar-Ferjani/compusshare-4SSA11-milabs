package org.example.campusshare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Trace les échanges confirmés reçus de manière asynchrone (événement ExchangeConfirmed)
 * afin d'ouvrir la possibilité de déposer des avis (Review).
 */
@Entity
@Table(name = "confirmed_exchanges")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmedExchange {

    @Id
    private Long exchangeId;

    private String exchangeUuid;

    private Long requesterId;

    private Long providerId;

    @Column(nullable = false)
    private boolean reviewOpened = true;

    @Column(nullable = false)
    private LocalDateTime confirmedAt;

    @PrePersist
    public void prePersist() {
        if (confirmedAt == null) {
            confirmedAt = LocalDateTime.now();
        }
    }
}
