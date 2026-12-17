package tn.esprit.catalogue.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Message reçu de Prêt de matériel (loan.started / loan.returned).
 * Seul listingId est indispensable pour Catalogue ; les autres champs sont ignorés.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LoanEvent(String loanId, String listingId) {}
