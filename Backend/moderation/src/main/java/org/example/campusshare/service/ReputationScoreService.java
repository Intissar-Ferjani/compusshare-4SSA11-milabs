package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.client.dto.UserSummaryDto;
import org.example.campusshare.dto.UserReputationDetailsDto;
import org.example.campusshare.entity.Badge;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.repository.BadgeRepository;
import org.example.campusshare.repository.ReportRepository;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.example.campusshare.repository.UserBadgeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReputationScoreService {

    private final ReputationScoreRepository reputationScoreRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final BadgeRepository badgeRepository;
    private final ReportRepository reportRepository;
    private final IntegrationSyncService integrationSyncService;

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
     * Met à jour automatiquement le score après un nouvel avis.
     */
    public ReputationScore updateScoreAfterReview(Long userId, int newRating) {
        Optional<ReputationScore> scoreOpt = reputationScoreRepository.findById(userId);

        ReputationScore score;
        if (scoreOpt.isPresent()) {
            score = scoreOpt.get();
            int totalReviews = score.getReviewCount();
            double currentAverage = score.getAverageRating();
            double newAverage = ((currentAverage * totalReviews) + newRating) / (totalReviews + 1);
            score.setAverageRating(newAverage);
            score.setReviewCount(totalReviews + 1);
        } else {
            score = new ReputationScore();
            score.setUserId(userId);
            score.setAverageRating((double) newRating);
            score.setReviewCount(1);
        }

        return reputationScoreRepository.save(score);
    }

    /**
     * Agrège les données locales (score, badges, signalements) et les infos utilisateur
     * récupérées en synchrone via OpenFeign auprès de user-service.
     */
    public UserReputationDetailsDto getUserReputationDetails(Long userId) {
        Optional<UserSummaryDto> userOpt = integrationSyncService.fetchUser(userId);
        ReputationScore score = reputationScoreRepository.findById(userId)
                .orElse(new ReputationScore(userId, 0.0, 0));

        List<String> badgeNames = userBadgeRepository.findByUserId(userId).stream()
                .map(ub -> badgeRepository.findById(ub.getBadgeId())
                        .map(Badge::getName)
                        .orElse("Badge #" + ub.getBadgeId()))
                .toList();

        long reportsCount = reportRepository.countByTargetIdAndTargetType(userId, "USER");

        return new UserReputationDetailsDto(
                userId,
                userOpt.map(UserSummaryDto::email).orElse(null),
                userOpt.map(UserSummaryDto::role).orElse(null),
                userOpt.map(UserSummaryDto::verified).orElse(null),
                userOpt.map(UserSummaryDto::active).orElse(null),
                score.getAverageRating(),
                score.getReviewCount(),
                badgeNames,
                reportsCount
        );
    }
}
