package org.example.campusshare.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Review;
import org.example.campusshare.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<Review> ajouterReview(@Valid @RequestBody Review review) {
        Review created = reviewService.ajouterReview(review);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Review>> afficherReviews() {
        List<Review> reviews = reviewService.afficherReviews();
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> trouverReview(@PathVariable Long id) {
        return reviewService.trouverReview(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Review> modifierReview(@PathVariable Long id, @RequestBody Review review) {
        return reviewService.trouverReview(id)
                .map(avisExistant -> ResponseEntity.ok(
                        reviewService.modifierReview(id, avisExistant, review)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerReview(@PathVariable Long id) {
        reviewService.supprimerReview(id);
        return ResponseEntity.noContent().build();
    }
}
