package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Badge;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.entity.UserBadge;
import org.example.campusshare.event.BadgeAwardedEvent;
import org.example.campusshare.producer.ModerationProducer;
import org.example.campusshare.repository.BadgeRepository;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.example.campusshare.repository.UserBadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BadgeService {

    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final ReputationScoreRepository reputationScoreRepository;
    private final ModerationProducer moderationProducer;
    private final IntegrationSyncService integrationSyncService;

    public Badge createBadge(Badge badge) {
        return badgeRepository.save(badge);
    }

    public List<Badge> getAllBadges() {
        return badgeRepository.findAll();
    }

    public Optional<Badge> getBadgeById(Long id) {
        return badgeRepository.findById(id);
    }

    public Optional<Badge> getBadgeByName(String name) {
        return badgeRepository.findByName(name);
    }

    public Badge updateBadge(Long id, Badge badge) {
        badge.setId(id);
        return badgeRepository.save(badge);
    }

    public void deleteBadge(Long id) {
        badgeRepository.deleteById(id);
    }

    /**
     * Vérifie les seuils des badges après mise à jour du ReputationScore,
     * attribue les nouveaux badges et publie l'événement asynchrone BadgeAwarded.
     */
    @Transactional
    public List<Badge> checkAndAwardBadges(Long userId) {
        Optional<ReputationScore> scoreOpt = reputationScoreRepository.findById(userId);
        if (scoreOpt.isEmpty()) {
            return List.of();
        }

        int reviewCount = scoreOpt.get().getReviewCount();
        List<Badge> awardedBadges = new ArrayList<>();

        for (Badge badge : badgeRepository.findAll()) {
            if (reviewCount >= badge.getThreshold()
                    && !userBadgeRepository.existsByUserIdAndBadgeId(userId, badge.getId())) {
                UserBadge userBadge = new UserBadge();
                userBadge.setUserId(userId);
                userBadge.setBadgeId(badge.getId());
                userBadge.setAwardedAt(LocalDateTime.now());
                UserBadge saved = userBadgeRepository.save(userBadge);

                awardedBadges.add(badge);

                moderationProducer.publishBadgeAwarded(new BadgeAwardedEvent(
                        userId,
                        badge.getId(),
                        badge.getName(),
                        badge.getDescription(),
                        saved.getAwardedAt()
                ));
                integrationSyncService.sendNotification(
                        userId,
                        "BADGE_AWARDED",
                        "Félicitations ! Vous avez obtenu le badge : " + badge.getName()
                );
            }
        }
        return awardedBadges;
    }
}
