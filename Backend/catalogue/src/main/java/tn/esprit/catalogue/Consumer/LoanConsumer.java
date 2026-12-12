package tn.esprit.catalogue.Consumer;

import model.Listing;
import model.ListingStatus;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import repository.ListingRepository;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LoanConsumer {

    private static final Pattern LISTING_ID = Pattern.compile("listingId=([^,\\s]+)");

    private final ListingRepository listings;

    public LoanConsumer(ListingRepository listings) {
        this.listings = listings;
    }

    @RabbitListener(queues = tn.esprit.catalogue.config.LoanRabbitConfig.CATALOGUE_LOAN_QUEUE)
    public void recevoir(String message) {
        System.out.println("CATALOGUE a reçu : " + message);

        String event = message.split("\\|")[0].trim();
        Matcher m = LISTING_ID.matcher(message);
        if (!m.find()) {
            System.out.println("Message ignoré : listingId introuvable");
            return;
        }
        String listingId = m.group(1);

        Listing listing = listings.findById(listingId).orElse(null);
        if (listing == null) {
            System.out.println("Annonce introuvable : " + listingId);
            return; // ne pas lever d'exception, sinon le message est relivré en boucle
        }

        switch (event) {
            case "LoanStarted"  -> listing.setStatus(ListingStatus.ON_LOAN);
            case "LoanReturned" -> listing.setStatus(ListingStatus.AVAILABLE);
            default -> { return; }
        }
        listings.save(listing);
        System.out.println("Annonce " + listingId + " -> " + listing.getStatus());
    }
}