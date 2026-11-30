package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Badge;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.entity.UserBadge;
import org.example.campusshare.repository.BadgeRepository;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.example.campusshare.repository.UserBadgeRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BadgeService {
    
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final ReputationScoreRepository reputationScoreRepository;
    
    public Badge createBadge(Badge badge) {
        return badgeRepository.save(badge);
    }
    
    public List<Badge> getAllBadges() {
        return badgeRepository.findAll();
    }
    
    public java.util.Optional<Badge> getBadgeById(Long id) {
        return badgeRepository.findById(id);
    }
    
    public Badge updateBadge(Long id, Badge badge) {
        badge.setId(id);
        return badgeRepository.save(badge);
    }
    
    public void deleteBadge(Long id) {
        badgeRepository.deleteById(id);
    }
    
    /**
     * Vérifier et attribuer automatiquement les badges selon les critères
     * À appeler après chaque mise à jour du ReputationScore
     */
    public void checkAndAwardBadges(Long userId) {
        // Récupérer le score de réputation de l'utilisateur
        java.util.Optional<ReputationScore> scoreOpt = reputationScoreRepository.findById(userId);
        
        if (scoreOpt.isEmpty()) {
            return; // Pas de score, pas de badge
        }
        
        ReputationScore score = scoreOpt.get();
        int reviewCount = score.getReviewCount();
        
        // Récupérer tous les badges
        List<Badge> allBadges = badgeRepository.findAll();
        
        for (Badge badge : allBadges) {
            // Vérifier si l'utilisateur atteint le seuil
            if (reviewCount >= badge.getThreshold()) {
                // Vérifier si l'utilisateur n'a pas déjà ce badge
                List<UserBadge> existingBadges = userBadgeRepository.findAll().stream()
                    .filter(ub -> ub.getUserId().equals(userId) && ub.getBadgeId().equals(badge.getId()))
                    .toList();
                
                if (existingBadges.isEmpty()) {
                    // Attribuer le badge
                    UserBadge userBadge = new UserBadge();
                    userBadge.setUserId(userId);
                    userBadge.setBadgeId(badge.getId());
                    userBadge.setAwardedAt(LocalDateTime.now());
                    userBadgeRepository.save(userBadge);
                }
            }
        }
    }
}
