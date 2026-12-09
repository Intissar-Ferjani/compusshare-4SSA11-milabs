package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReputationScoreService {
    
    private final ReputationScoreRepository reputationScoreRepository;
    
    public ReputationScore createReputationScore(ReputationScore reputationScore) {
        return reputationScoreRepository.save(reputationScore);
    }
    
    public List<ReputationScore> getAllReputationScores() {
        return reputationScoreRepository.findAll();
    }
    
    public Optional<ReputationScore> getReputationScoreByUserId(Long userId) {
        return reputationScoreRepository.findById(userId);
    }
    
    public ReputationScore updateReputationScore(Long userId, ReputationScore reputationScore) {
        reputationScore.setUserId(userId);
        return reputationScoreRepository.save(reputationScore);
    }
    
    public void deleteReputationScore(Long userId) {
        reputationScoreRepository.deleteById(userId);
    }
    
    /**
     * Mettre à jour automatiquement le score après un nouvel avis
     * Cette méthode sera appelée quand un Review est créé
     */
    public ReputationScore updateScoreAfterReview(Long userId, int newRating) {
        Optional<ReputationScore> scoreOpt = reputationScoreRepository.findById(userId);
        
        ReputationScore score;
        if (scoreOpt.isPresent()) {
            // Utilisateur existe déjà
            score = scoreOpt.get();
            int totalReviews = score.getReviewCount();
            double currentAverage = score.getAverageRating();
            
            // Calculer la nouvelle moyenne
            double newAverage = ((currentAverage * totalReviews) + newRating) / (totalReviews + 1);
            
            score.setAverageRating(newAverage);
            score.setReviewCount(totalReviews + 1);
        } else {
            // Premier avis pour cet utilisateur
            score = new ReputationScore();
            score.setUserId(userId);
            score.setAverageRating((double) newRating);
            score.setReviewCount(1);
        }
        
        return reputationScoreRepository.save(score);
    }
}
