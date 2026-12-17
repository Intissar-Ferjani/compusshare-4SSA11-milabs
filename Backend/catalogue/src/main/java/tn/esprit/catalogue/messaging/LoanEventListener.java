package tn.esprit.catalogue.messaging;

import model.ListingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import service.CatalogueService;
import tn.esprit.catalogue.config.RabbitConfig;
import tn.esprit.catalogue.event.LoanEvent;

@Component
public class LoanEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoanEventListener.class);

    private final CatalogueService catalogueService;

    public LoanEventListener(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    /** LoanStarted -> l'annonce passe à ON_LOAN. */
    @RabbitListener(queues = RabbitConfig.QUEUE_LOAN_STARTED)
    public void onLoanStarted(LoanEvent event) {
        log.info("LoanStarted reçu : {}", event);
        applyStatus(event, ListingStatus.ON_LOAN);
    }

    /** LoanReturned -> l'annonce repasse à AVAILABLE. */
    @RabbitListener(queues = RabbitConfig.QUEUE_LOAN_RETURNED)
    public void onLoanReturned(LoanEvent event) {
        log.info("LoanReturned reçu : {}", event);
        applyStatus(event, ListingStatus.AVAILABLE);
    }

    private void applyStatus(LoanEvent event, ListingStatus status) {
        if (event == null || event.listingId() == null) {
            log.warn("Événement ignoré : listingId manquant");
            return;
        }
        try {
            catalogueService.updateStatus(event.listingId(), status);
        } catch (RuntimeException e) {
            // Annonce introuvable : on journalise sans relancer, sinon le message boucle indéfiniment.
            log.warn("Statut non mis à jour pour {} : {}", event.listingId(), e.getMessage());
        }
    }
}
