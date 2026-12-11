package controller;

import model.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.CatalogueService;

import java.util.List;
@ComponentScan(basePackages = {"controller", "service", "model", "repository"})
@SpringBootApplication
@RestController
@RequestMapping("/api")
public class CatalogueController {

    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    // --- Listings ---
    @PostMapping("/listings")
    public ResponseEntity<Listing> createListing(@RequestBody Listing listing) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createListing(listing));
    }

    @GetMapping("/listings")
    public ResponseEntity<List<Listing>> getListings(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String filiere,
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) ListingType type
    ) {
        return ResponseEntity.ok(catalogueService.getAllListings(keyword, categoryId, filiere, niveau, type));
    }

    @GetMapping("/listings/{id}")
    public ResponseEntity<Listing> getListingById(@PathVariable String id) {
        return ResponseEntity.ok(catalogueService.getListingById(id));
    }

    @PutMapping("/listings/{id}")
    public ResponseEntity<Listing> updateListing(@PathVariable String id, @RequestBody Listing listing) {
        return ResponseEntity.ok(catalogueService.updateListing(id, listing));
    }

    @PatchMapping("/listings/{id}/status")
    public ResponseEntity<Listing> updateStatus(@PathVariable String id, @RequestParam ListingStatus status) {
        return ResponseEntity.ok(catalogueService.updateStatus(id, status));
    }

    @DeleteMapping("/listings/{id}")
    public ResponseEntity<Void> deleteListing(@PathVariable String id) {
        catalogueService.deleteListing(id);
        return ResponseEntity.noContent().build();
    }

    // --- Categories ---
    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createCategory(category));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getCategories() {
        return ResponseEntity.ok(catalogueService.getAllCategories());
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable String id, @RequestBody Category category) {
        return ResponseEntity.ok(catalogueService.updateCategory(id, category));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String id) {
        catalogueService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    // --- Alerts ---
    @PostMapping("/alerts")
    public ResponseEntity<Alert> createAlert(@RequestBody Alert alert) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createAlert(alert));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<Alert>> getAlerts() {
        return ResponseEntity.ok(catalogueService.getAllAlerts());
    }
}