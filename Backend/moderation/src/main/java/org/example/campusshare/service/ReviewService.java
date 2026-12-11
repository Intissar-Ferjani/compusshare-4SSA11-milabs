package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Review;
import org.example.campusshare.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReputationScoreService reputationScoreService;
    private final BadgeService badgeService;
    private final IntegrationSyncService integrationSyncService;

    @Transactional
    public Review ajouterReview(Review review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("La note (rating) doit être comprise entre 1 et 5.");
        }
        if (review.getAuthorId() == null || review.getTargetId() == null) {
            throw new IllegalArgumentException("authorId et targetId sont obligatoires.");
        }
        if (review.getAuthorId().equals(review.getTargetId())) {
            throw new IllegalArgumentException("Un utilisateur ne peut pas s'évaluer lui-même.");
        }

        // Vérification synchrone via OpenFeign auprès de user-service
        integrationSyncService.verifyUserActive(review.getAuthorId(), "auteur");
        integrationSyncService.verifyUserActive(review.getTargetId(), "destinataire");

        Review saved = reviewRepository.save(review);

        // Mise à jour automatique du score de réputation et attribution des badges (-> BadgeAwarded)
        reputationScoreService.updateScoreAfterReview(saved.getTargetId(), saved.getRating());
        badgeService.checkAndAwardBadges(saved.getTargetId());

        return saved;
    }

    @Transactional
    public Review modifierReview(Long id, Review existing, Review updated) {
        if (updated.getRating() < 1 || updated.getRating() > 5) {
            throw new IllegalArgumentException("La note (rating) doit être comprise entre 1 et 5.");
        }
        existing.setExchangeId(updated.getExchangeId());
        existing.setAuthorId(updated.getAuthorId());
        existing.setTargetId(updated.getTargetId());
        existing.setRating(updated.getRating());
        existing.setComment(updated.getComment());
        return reviewRepository.save(existing);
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
