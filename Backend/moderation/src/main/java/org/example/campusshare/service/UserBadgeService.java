package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Badge;
import org.example.campusshare.entity.UserBadge;
import org.example.campusshare.event.BadgeAwardedEvent;
import org.example.campusshare.producer.ModerationProducer;
import org.example.campusshare.repository.BadgeRepository;
import org.example.campusshare.repository.UserBadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserBadgeService {

    private final UserBadgeRepository userBadgeRepository;
    private final BadgeRepository badgeRepository;
    private final ModerationProducer moderationProducer;
    private final IntegrationSyncService integrationSyncService;

    @Transactional
    public UserBadge createUserBadge(UserBadge userBadge) {
        integrationSyncService.verifyUserActive(userBadge.getUserId(), "bénéficiaire");

        if (userBadgeRepository.existsByUserIdAndBadgeId(userBadge.getUserId(), userBadge.getBadgeId())) {
            throw new IllegalStateException("L'utilisateur possède déjà ce badge.");
        }

        UserBadge saved = userBadgeRepository.save(userBadge);

        Optional<Badge> badgeOpt = badgeRepository.findById(saved.getBadgeId());
        String badgeName = badgeOpt.map(Badge::getName).orElse("Badge #" + saved.getBadgeId());
        String badgeDesc = badgeOpt.map(Badge::getDescription).orElse(null);

        moderationProducer.publishBadgeAwarded(new BadgeAwardedEvent(
                saved.getUserId(),
                saved.getBadgeId(),
                badgeName,
                badgeDesc,
                saved.getAwardedAt()
        ));
        integrationSyncService.sendNotification(
                saved.getUserId(),
                "BADGE_AWARDED",
                "Félicitations ! Vous avez obtenu le badge : " + badgeName
        );

        return saved;
    }

    public List<UserBadge> getAllUserBadges() {
        return userBadgeRepository.findAll();
    }

    public List<UserBadge> getUserBadgesByUserId(Long userId) {
        return userBadgeRepository.findByUserId(userId);
    }

    public List<UserBadge> getUserBadgesByBadgeId(Long badgeId) {
        return userBadgeRepository.findByBadgeId(badgeId);
    }

    public Optional<UserBadge> getUserBadgeById(Long id) {
        return userBadgeRepository.findById(id);
    }

    public UserBadge updateUserBadge(Long id, UserBadge userBadge) {
        userBadge.setId(id);
        return userBadgeRepository.save(userBadge);
    }

    public void deleteUserBadge(Long id) {
        userBadgeRepository.deleteById(id);
    }
}
