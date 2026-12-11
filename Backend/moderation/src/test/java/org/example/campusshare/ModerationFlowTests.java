package org.example.campusshare;

import org.example.campusshare.consumer.ExchangeConfirmedConsumer;
import org.example.campusshare.entity.Badge;
import org.example.campusshare.entity.ConfirmedExchange;
import org.example.campusshare.entity.ModerationAction;
import org.example.campusshare.entity.Report;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.entity.Review;
import org.example.campusshare.entity.UserBadge;
import org.example.campusshare.enums.Decision;
import org.example.campusshare.enums.ReportStatus;
import org.example.campusshare.event.BadgeAwardedEvent;
import org.example.campusshare.event.ExchangeConfirmedEvent;
import org.example.campusshare.event.ReportSubmittedEvent;
import org.example.campusshare.event.UserSuspendedEvent;
import org.example.campusshare.producer.ModerationProducer;
import org.example.campusshare.repository.BadgeRepository;
import org.example.campusshare.repository.ConfirmedExchangeRepository;
import org.example.campusshare.repository.ModerationActionRepository;
import org.example.campusshare.repository.ReportRepository;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.example.campusshare.repository.ReviewRepository;
import org.example.campusshare.repository.UserBadgeRepository;
import org.example.campusshare.service.BadgeService;
import org.example.campusshare.service.IntegrationSyncService;
import org.example.campusshare.service.ModerationActionService;
import org.example.campusshare.service.ReportService;
import org.example.campusshare.service.ReputationScoreService;
import org.example.campusshare.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModerationFlowTests {

    @Mock private ReviewRepository reviewRepository;
    @Mock private ReputationScoreRepository reputationScoreRepository;
    @Mock private BadgeRepository badgeRepository;
    @Mock private UserBadgeRepository userBadgeRepository;
    @Mock private ReportRepository reportRepository;
    @Mock private ModerationActionRepository moderationActionRepository;
    @Mock private ConfirmedExchangeRepository confirmedExchangeRepository;
    @Mock private ModerationProducer moderationProducer;
    @Mock private IntegrationSyncService integrationSyncService;

    @Test
    void reviewUpdatesScoreAwardsBadgeAndPublishesBadgeAwarded() {
        ReputationScoreService scoreService = new ReputationScoreService(
                reputationScoreRepository, userBadgeRepository, badgeRepository, reportRepository, integrationSyncService);
        BadgeService badgeService = new BadgeService(
                badgeRepository, userBadgeRepository, reputationScoreRepository, moderationProducer, integrationSyncService);
        ReviewService reviewService = new ReviewService(
                reviewRepository, scoreService, badgeService, integrationSyncService);

        Review review = new Review(null, 100L, 1L, 2L, 5, "Super échange", null);
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        ReputationScore savedScore = new ReputationScore(2L, 5.0, 1);
        when(reputationScoreRepository.findById(2L)).thenReturn(Optional.empty(), Optional.of(savedScore));
        when(reputationScoreRepository.save(any(ReputationScore.class))).thenAnswer(inv -> inv.getArgument(0));

        Badge firstBadge = new Badge(1L, "Premier Avis", "1 avis reçu", 1);
        when(badgeRepository.findAll()).thenReturn(List.of(firstBadge));
        when(userBadgeRepository.existsByUserIdAndBadgeId(2L, 1L)).thenReturn(false);
        when(userBadgeRepository.save(any(UserBadge.class))).thenAnswer(inv -> inv.getArgument(0));

        Review created = reviewService.ajouterReview(review);

        assertThat(created.getId()).isEqualTo(10L);
        verify(integrationSyncService).verifyUserActive(1L, "auteur");
        verify(integrationSyncService).verifyUserActive(2L, "destinataire");

        ArgumentCaptor<BadgeAwardedEvent> eventCaptor = ArgumentCaptor.forClass(BadgeAwardedEvent.class);
        verify(moderationProducer).publishBadgeAwarded(eventCaptor.capture());
        assertThat(eventCaptor.getValue().userId()).isEqualTo(2L);
        assertThat(eventCaptor.getValue().badgeName()).isEqualTo("Premier Avis");
        verify(integrationSyncService).sendNotification(eq(2L), eq("BADGE_AWARDED"), any(String.class));
    }

    @Test
    void createReportPublishesReportSubmittedEvent() {
        ReportService reportService = new ReportService(reportRepository, moderationProducer, integrationSyncService);
        Report report = new Report(null, 1L, "USER", 5L, "Spam", ReportStatus.OPEN, null);

        when(reportRepository.save(any(Report.class))).thenAnswer(inv -> {
            Report r = inv.getArgument(0);
            r.setId(42L);
            r.setCreatedAt(LocalDateTime.now());
            return r;
        });

        Report saved = reportService.createReport(report);

        assertThat(saved.getId()).isEqualTo(42L);
        verify(integrationSyncService).verifyUserActive(1L, "rapporteur");
        verify(integrationSyncService).verifyUserActive(5L, "utilisateur signalé");

        ArgumentCaptor<ReportSubmittedEvent> captor = ArgumentCaptor.forClass(ReportSubmittedEvent.class);
        verify(moderationProducer).publishReportSubmitted(captor.capture());
        assertThat(captor.getValue().reportId()).isEqualTo(42L);
        assertThat(captor.getValue().targetId()).isEqualTo(5L);
    }

    @Test
    void suspendUserActionResolvesReportAndPublishesUserSuspended() {
        ModerationActionService actionService = new ModerationActionService(
                moderationActionRepository, reportRepository, moderationProducer, integrationSyncService);

        Report report = new Report(7L, 1L, "USER", 5L, "Abus grave", ReportStatus.OPEN, LocalDateTime.now());
        when(reportRepository.findById(7L)).thenReturn(Optional.of(report));
        when(moderationActionRepository.save(any(ModerationAction.class))).thenAnswer(inv -> {
            ModerationAction a = inv.getArgument(0);
            a.setId(99L);
            a.setActionAt(LocalDateTime.now());
            return a;
        });

        ModerationAction action = new ModerationAction(null, 7L, 99L, Decision.SUSPEND_USER, "Compte suspendu", null);
        actionService.createModerationAction(action);

        assertThat(report.getStatus()).isEqualTo(ReportStatus.RESOLVED);
        verify(reportRepository).save(report);

        ArgumentCaptor<UserSuspendedEvent> captor = ArgumentCaptor.forClass(UserSuspendedEvent.class);
        verify(moderationProducer).publishUserSuspended(captor.capture());
        assertThat(captor.getValue().userId()).isEqualTo(5L);
        assertThat(captor.getValue().reportId()).isEqualTo(7L);
        verify(integrationSyncService).suspendUser(5L);
        verify(integrationSyncService).sendNotification(eq(5L), eq("USER_SUSPENDED"), any(String.class));
    }

    @Test
    void reactivateUserActionResolvesReportAndReactivatesUser() {
        ModerationActionService actionService = new ModerationActionService(
                moderationActionRepository, reportRepository, moderationProducer, integrationSyncService);

        Report report = new Report(8L, 1L, "USER", 5L, "Demande de réactivation", ReportStatus.OPEN, LocalDateTime.now());
        when(reportRepository.findById(8L)).thenReturn(Optional.of(report));
        when(moderationActionRepository.save(any(ModerationAction.class))).thenAnswer(inv -> inv.getArgument(0));

        ModerationAction action = new ModerationAction(null, 8L, 1L, Decision.REACTIVATE_USER, "Compte rétabli", null);
        actionService.createModerationAction(action);

        assertThat(report.getStatus()).isEqualTo(ReportStatus.RESOLVED);
        verify(integrationSyncService).reactivateUser(5L);
        verify(integrationSyncService).sendNotification(eq(5L), eq("USER_REACTIVATED"), any(String.class));
    }

    @Test
    void moderationRulesRejectAlreadyProcessedReportAndInvalidTargetType() {
        ModerationActionService actionService = new ModerationActionService(
                moderationActionRepository, reportRepository, moderationProducer, integrationSyncService);

        Report resolvedReport = new Report(10L, 1L, "USER", 5L, "Déjà traité", ReportStatus.RESOLVED, LocalDateTime.now());
        when(reportRepository.findById(10L)).thenReturn(Optional.of(resolvedReport));

        ModerationAction actionOnResolved = new ModerationAction(null, 10L, 1L, Decision.WARN, "Double action", null);
        assertThatThrownBy(() -> actionService.createModerationAction(actionOnResolved))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("déjà été traité");

        Report listingReport = new Report(11L, 1L, "LISTING", 30L, "Annonce invalide", ReportStatus.OPEN, LocalDateTime.now());
        when(reportRepository.findById(11L)).thenReturn(Optional.of(listingReport));

        ModerationAction suspendOnListing = new ModerationAction(null, 11L, 1L, Decision.SUSPEND_USER, "Test", null);
        assertThatThrownBy(() -> actionService.createModerationAction(suspendOnListing))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("USER");
    }

    @Test
    void exchangeConfirmedConsumerOpensReviewInitializesReputationAndIgnoresDuplicates() {
        BadgeService badgeService = new BadgeService(
                badgeRepository, userBadgeRepository, reputationScoreRepository, moderationProducer, integrationSyncService);
        ExchangeConfirmedConsumer consumer = new ExchangeConfirmedConsumer(
                confirmedExchangeRepository, reputationScoreRepository, badgeService);

        when(confirmedExchangeRepository.findById(55L)).thenReturn(Optional.empty());
        when(reputationScoreRepository.existsById(11L)).thenReturn(false);
        when(reputationScoreRepository.existsById(22L)).thenReturn(true);
        when(reputationScoreRepository.findById(11L)).thenReturn(Optional.of(new ReputationScore(11L, 0.0, 0)));
        when(reputationScoreRepository.findById(22L)).thenReturn(Optional.of(new ReputationScore(22L, 0.0, 0)));
        when(badgeRepository.findAll()).thenReturn(List.of());

        ExchangeConfirmedEvent event = new ExchangeConfirmedEvent(
                55L, "550e8400-e29b-41d4-a716-446655440000", 11L, 22L, LocalDateTime.now());
        consumer.handleExchangeConfirmed(event);

        ArgumentCaptor<ConfirmedExchange> confirmedCaptor = ArgumentCaptor.forClass(ConfirmedExchange.class);
        verify(confirmedExchangeRepository).save(confirmedCaptor.capture());
        assertThat(confirmedCaptor.getValue().getExchangeId()).isEqualTo(55L);
        assertThat(confirmedCaptor.getValue().isReviewOpened()).isTrue();

        ArgumentCaptor<ReputationScore> scoreCaptor = ArgumentCaptor.forClass(ReputationScore.class);
        verify(reputationScoreRepository).save(scoreCaptor.capture());
        assertThat(scoreCaptor.getValue().getUserId()).isEqualTo(11L);
        assertThat(scoreCaptor.getValue().getReviewCount()).isEqualTo(0);

        // Un doublon doit être ignoré sans ré-enregistrer
        when(confirmedExchangeRepository.findById(55L)).thenReturn(Optional.of(confirmedCaptor.getValue()));
        consumer.handleExchangeConfirmed(event);
        verify(confirmedExchangeRepository, org.mockito.Mockito.times(1)).save(any());
        verify(reputationScoreRepository, never()).save(new ReputationScore(22L, 0.0, 0));
    }
}
