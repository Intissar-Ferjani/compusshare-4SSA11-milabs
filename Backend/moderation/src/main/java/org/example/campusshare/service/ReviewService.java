package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Review;
import org.example.campusshare.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public Review ajouterReview(Review review) {
        return reviewRepository.save(review);
    }

    public List<Review> afficherReviews() {
        return reviewRepository.findAll();
    }

    public Optional<Review> trouverReview(Long id) {
        return reviewRepository.findById(id);
    }

    public void supprimerReview(Long id) {
        reviewRepository.deleteById(id);
    }
}
