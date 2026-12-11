package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.ModerationAction;
import org.example.campusshare.entity.Report;
import org.example.campusshare.enums.Decision;
import org.example.campusshare.enums.ReportStatus;
import org.example.campusshare.event.UserSuspendedEvent;
import org.example.campusshare.producer.ModerationProducer;
import org.example.campusshare.repository.ModerationActionRepository;
import org.example.campusshare.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ModerationActionService {

    private final ModerationActionRepository moderationActionRepository;
    private final ReportRepository reportRepository;
    private final ModerationProducer moderationProducer;
    private final IntegrationSyncService integrationSyncService;

    @Transactional
    public ModerationAction createModerationAction(ModerationAction moderationAction) {
        Report report = reportRepository.findById(moderationAction.getReportId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Signalement introuvable : id=" + moderationAction.getReportId()));

        ModerationAction saved = moderationActionRepository.save(moderationAction);

        // Mise à jour automatique du statut du signalement
        report.setStatus(saved.getDecision() == Decision.DISMISS
                ? ReportStatus.REJECTED
                : ReportStatus.RESOLVED);
        reportRepository.save(report);

        applyDecisionEffects(saved, report);

        return saved;
    }

    public List<ModerationAction> getAllModerationActions() {
        return moderationActionRepository.findAll();
    }

    public Optional<ModerationAction> getModerationActionById(Long id) {
        return moderationActionRepository.findById(id);
    }

    public List<ModerationAction> getActionsByReportId(Long reportId) {
        return moderationActionRepository.findByReportId(reportId);
    }

    public List<ModerationAction> getActionsByAdminId(Long adminId) {
        return moderationActionRepository.findByAdminId(adminId);
    }

    @Transactional
    public ModerationAction updateModerationAction(Long id, ModerationAction moderationAction) {
        moderationAction.setId(id);
        ModerationAction saved = moderationActionRepository.save(moderationAction);
        if (saved.getReportId() != null) {
            reportRepository.findById(saved.getReportId()).ifPresent(report -> {
                report.setStatus(saved.getDecision() == Decision.DISMISS
                        ? ReportStatus.REJECTED
                        : ReportStatus.RESOLVED);
                reportRepository.save(report);
                applyDecisionEffects(saved, report);
            });
        }
        return saved;
    }

    public void deleteModerationAction(Long id) {
        moderationActionRepository.deleteById(id);
    }

    private void applyDecisionEffects(ModerationAction action, Report report) {
        if (action.getDecision() == Decision.SUSPEND_USER) {
            String reason = (action.getNote() != null && !action.getNote().isBlank())
                    ? action.getNote()
                    : report.getReason();

            // 1. Publication asynchrone RabbitMQ -> User/Auth (active=false) & Notification
            moderationProducer.publishUserSuspended(new UserSuspendedEvent(
                    report.getTargetId(),
                    report.getId(),
                    action.getAdminId(),
                    reason,
                    action.getActionAt() != null ? action.getActionAt() : LocalDateTime.now()
            ));

            // 2. Appel synchrone OpenFeign -> user-service & notification-service
            integrationSyncService.suspendUser(report.getTargetId());
            integrationSyncService.sendNotification(
                    report.getTargetId(),
                    "USER_SUSPENDED",
                    "Votre compte a été suspendu par la modération. Raison : " + reason
            );
        } else if (action.getDecision() == Decision.WARN || action.getDecision() == Decision.HIDE_CONTENT) {
            String msg = action.getDecision() == Decision.WARN
                    ? "Avertissement de modération : " + (action.getNote() != null ? action.getNote() : report.getReason())
                    : "Un contenu vous concernant a été masqué suite à un signalement.";
            integrationSyncService.sendNotification(
                    report.getTargetId(),
                    "MODERATION_" + action.getDecision().name(),
                    msg
            );
        }
    }
}
