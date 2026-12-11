package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event reçu quand un prêt est retourné
 * Produit par: Loan Service (Prêt de matériel)
 * Consommé par: Moderation (pour notification)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanReturnedEvent {
    private Long loanId;
    private Long listingId;
    private Long borrowerId;
    private Long lenderId;
}
