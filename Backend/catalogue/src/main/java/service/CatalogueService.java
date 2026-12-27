package service;

import model.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import repository.*;

import java.util.List;

@Service
public class CatalogueService {

    private final ListingRepository listingRepository;
    private final CategoryRepository categoryRepository;
    private final AlertRepository alertRepository;

    public CatalogueService(ListingRepository listingRepository,
                            CategoryRepository categoryRepository,
                            AlertRepository alertRepository) {
        this.listingRepository = listingRepository;
        this.categoryRepository = categoryRepository;
        this.alertRepository = alertRepository;
    }

    // --- Listings CRUD ---
    public Listing createListing(Listing listing) {
        if (listing.getStatus() == null) {
            listing.setStatus(ListingStatus.AVAILABLE);
        }
        return listingRepository.save(listing);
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing introuvable : " + id));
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