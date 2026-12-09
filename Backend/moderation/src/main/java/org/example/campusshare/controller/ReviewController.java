package org.example.campusshare.controller;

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
    public ResponseEntity<Review> ajouterReview(@RequestBody Review review) {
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
                .map(avisExistant -> {
                    avisExistant.setExchangeId(review.getExchangeId());
                    avisExistant.setAuthorId(review.getAuthorId());
                    avisExistant.setTargetId(review.getTargetId());
                    avisExistant.setRating(review.getRating());
                    avisExistant.setComment(review.getComment());
                    Review avisModifie = reviewService.ajouterReview(avisExistant);
                    return ResponseEntity.ok(avisModifie);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerReview(@PathVariable Long id) {
        reviewService.supprimerReview(id);
        return ResponseEntity.noContent().build();
    }
}
