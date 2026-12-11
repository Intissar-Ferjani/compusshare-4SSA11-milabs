package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event reçu quand un échange est confirmé
 * Produit par: Exchange Service
 * Consommé par: Moderation (pour transférer des crédits et ouvrir des reviews)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeConfirmedEvent {
    private Long exchangeId;
    private Long borrowerId;
    private Long lenderId;
    private Integer creditAmount;
}
