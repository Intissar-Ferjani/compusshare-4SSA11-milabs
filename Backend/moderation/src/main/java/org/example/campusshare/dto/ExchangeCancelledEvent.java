package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event reçu quand un échange est annulé
 * Produit par: Exchange Service
 * Consommé par: Moderation (pour débloquer les crédits)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeCancelledEvent {
    private Long exchangeId;
    private Long borrowerId;
    private Integer creditAmount;
}
