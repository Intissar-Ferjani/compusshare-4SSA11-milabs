package tn.esprit.loanservice.service;

import feign.FeignException;
import org.springframework.stereotype.Service;
import tn.esprit.loanservice.client.CatalogueClient;
import tn.esprit.loanservice.client.CreditClient;
import tn.esprit.loanservice.client.UserClient;
import tn.esprit.loanservice.client.UserIds;
import tn.esprit.loanservice.client.dto.ListingDto;
import tn.esprit.loanservice.client.dto.UserDto;
import tn.esprit.loanservice.exception.PaymentRequiredException;
import tn.esprit.loanservice.exception.ResourceNotFoundException;

import java.util.UUID;

/** Appels synchrones aux autres microservices et règles qui en dépendent. */
@Service
public class RemoteDataService {

    private final CatalogueClient catalogue;
    private final UserClient users;
    private final CreditClient credits;

    public RemoteDataService(CatalogueClient catalogue, UserClient users, CreditClient credits) {
        this.catalogue = catalogue;
        this.users = users;
        this.credits = credits;
    }

    /** Vérifie auprès des trois services qu'un prêt peut être créé. */
    public void checkLoanAllowed(String listingId, UUID borrowerId, UUID lenderId) {
        ListingDto listing = findListing(listingId);
        if (!"ITEM".equals(listing.type())) {
            throw new IllegalStateException("L'annonce " + listingId + " ne concerne pas du matériel (type : " + listing.type() + ").");
        }
        if (!"AVAILABLE".equals(listing.status())) {
            throw new IllegalStateException("L'annonce " + listingId + " n'est pas disponible (statut : " + listing.status() + ").");
        }
        checkActive("L'emprunteur", findUser(borrowerId));
        checkActive("Le prêteur", findUser(lenderId));

        int price = listing.priceCredits() == null ? 0 : listing.priceCredits();
        if (price > 0) {
            int available = credits.findWallet(borrowerId).availableBalance();
            if (available < price) {
                throw new PaymentRequiredException("Crédits insuffisants : disponible=" + available + ", requis=" + price);
            }
        }
    }

    public ListingDto findListing(String listingId) {
        try {
            return catalogue.findById(listingId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Annonce introuvable : " + listingId);
        }
    }

    public UserDto findUser(UUID userId) {
        long id = UserIds.toUserServiceId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + userId));
        try {
            return users.findById(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Utilisateur introuvable : " + userId);
        }
    }

    private void checkActive(String role, UserDto user) {
        if (!user.active()) {
            throw new IllegalStateException(role + " a un compte désactivé.");
        }
    }
}
