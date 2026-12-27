package service;

import model.*;
import org.springframework.stereotype.Service;
import repository.AlertRepository;
import repository.CategoryRepository;
import repository.ListingRepository;
import tn.esprit.catalogue.event.AlertMatchedEvent;
import tn.esprit.catalogue.event.ListingCreatedEvent;
import tn.esprit.catalogue.messaging.CatalogueEventPublisher;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CatalogueService {

    private final ListingRepository listingRepository;
    private final CategoryRepository categoryRepository;
    private final AlertRepository alertRepository;
    private final CatalogueEventPublisher eventPublisher;

    public CatalogueService(ListingRepository listingRepository,
                            CategoryRepository categoryRepository,
                            AlertRepository alertRepository,
                            CatalogueEventPublisher eventPublisher) {
        this.listingRepository = listingRepository;
        this.categoryRepository = categoryRepository;
        this.alertRepository = alertRepository;
        this.eventPublisher = eventPublisher;
    }

    // --- Listings CRUD ---
    public Listing createListing(Listing listing) {
        if (listing.getStatus() == null) {
            listing.setStatus(ListingStatus.AVAILABLE);
        }
        Listing saved = listingRepository.save(listing);

        eventPublisher.publishListingCreated(new ListingCreatedEvent(
                saved.getId(), saved.getOwnerId(), saved.getTitle(), saved.getCategoryId(),
                saved.getType() != null ? saved.getType().name() : null,
                LocalDateTime.now()));

        matchAlerts(saved);
        return saved;
    }

    /** Matching interne : ListingCreated déclenche la comparaison avec les alertes actives. */
    private void matchAlerts(Listing listing) {
        // Une demande (WANTED) n'est pas une offre : elle ne déclenche pas d'alerte.
        if (listing.getType() == ListingType.WANTED) return;

        for (Alert alert : alertRepository.findByActiveTrue()) {
            if (alert.getUserId() != null && alert.getUserId().equals(listing.getOwnerId())) continue;
            if (matches(alert, listing)) {
                eventPublisher.publishAlertMatched(new AlertMatchedEvent(
                        alert.getId(), alert.getUserId(), listing.getId(),
                        listing.getTitle(), LocalDateTime.now()));
            }
        }
    }

    private boolean matches(Alert alert, Listing listing) {
        boolean hasCategory = alert.getCategoryId() != null && !alert.getCategoryId().isBlank();
        boolean hasKeywords = alert.getKeywords() != null && !alert.getKeywords().isBlank();
        if (!hasCategory && !hasKeywords) return false;

        if (hasCategory && !alert.getCategoryId().equals(listing.getCategoryId())) return false;

        if (hasKeywords) {
            String text = ((listing.getTitle() == null ? "" : listing.getTitle()) + " "
                    + (listing.getDescription() == null ? "" : listing.getDescription())).toLowerCase();
            boolean anyKeyword = false;
            for (String kw : alert.getKeywords().toLowerCase().split("[,\\s]+")) {
                if (!kw.isBlank() && text.contains(kw)) { anyKeyword = true; break; }
            }
            if (!anyKeyword) return false;
        }
        return true;
    }

    public List<Listing> getAllListings(String keyword, String categoryId, String filiere, String niveau, ListingType type) {
        return listingRepository.findAll().stream()
                .filter(l -> categoryId == null || categoryId.isBlank() || categoryId.equals(l.getCategoryId()))
                .filter(l -> filiere == null || filiere.isBlank() || (l.getFiliere() != null && l.getFiliere().equalsIgnoreCase(filiere)))
                .filter(l -> niveau == null || niveau.isBlank() || (l.getNiveau() != null && l.getNiveau().equalsIgnoreCase(niveau)))
                .filter(l -> type == null || type.equals(l.getType()))
                .filter(l -> {
                    if (keyword == null || keyword.isBlank()) return true;
                    String kw = keyword.toLowerCase();
                    boolean inTitle = l.getTitle() != null && l.getTitle().toLowerCase().contains(kw);
                    boolean inDesc = l.getDescription() != null && l.getDescription().toLowerCase().contains(kw);
                    return inTitle || inDesc;
                })
                .toList();
    }

    public Listing getListingById(String id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing introuvable : " + id));
    }

    public Listing updateListing(String id, Listing updated) {
        Listing existing = getListingById(id);
        existing.setType(updated.getType());
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategoryId(updated.getCategoryId());
        existing.setPriceCredits(updated.getPriceCredits());
        existing.setFiliere(updated.getFiliere());
        existing.setNiveau(updated.getNiveau());
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        return listingRepository.save(existing);
    }

    public Listing updateStatus(String id, ListingStatus status) {
        Listing existing = getListingById(id);
        existing.setStatus(status);
        return listingRepository.save(existing);
    }

    public void deleteListing(String id) {
        Listing existing = getListingById(id);
        listingRepository.delete(existing);
    }

    // --- Categories CRUD ---
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category updateCategory(String id, Category updated) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable : " + id));
        existing.setName(updated.getName());
        return categoryRepository.save(existing);
    }

    public void deleteCategory(String id) {
        categoryRepository.deleteById(id);
    }

    // --- Alerts ---
    public Alert createAlert(Alert alert) {
        return alertRepository.save(alert);
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }
}
