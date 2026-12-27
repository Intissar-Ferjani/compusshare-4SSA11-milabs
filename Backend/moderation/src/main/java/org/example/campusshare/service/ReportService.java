package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Report;
import org.example.campusshare.enums.ReportStatus;
import org.example.campusshare.event.ReportSubmittedEvent;
import org.example.campusshare.producer.ModerationProducer;
import org.example.campusshare.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ModerationProducer moderationProducer;
    private final IntegrationSyncService integrationSyncService;

    @Value("${campusshare.moderation.default-admin-id:1}")
    private Long defaultAdminId;

    @Transactional
    public Report createReport(Report report) {
        // Vérification synchrone via OpenFeign auprès de user-service
        integrationSyncService.verifyUserActive(report.getReporterId(), "rapporteur");
        if ("USER".equalsIgnoreCase(report.getTargetType())) {
            integrationSyncService.verifyUserActive(report.getTargetId(), "utilisateur signalé");
        }

        Report saved = reportRepository.save(report);

        // Publication asynchrone RabbitMQ -> Notification alerte l'administrateur
        moderationProducer.publishReportSubmitted(new ReportSubmittedEvent(
                saved.getId(),
                saved.getReporterId(),
                saved.getTargetType(),
                saved.getTargetId(),
                saved.getReason(),
                saved.getCreatedAt()
        ));

        // Notification synchrone complémentaire vers notification-service si disponible
        integrationSyncService.sendNotification(
                defaultAdminId,
                "REPORT_SUBMITTED",
                "Nouveau signalement #" + saved.getId() + " (" + saved.getTargetType()
                        + " id=" + saved.getTargetId() + ") : " + saved.getReason()
        );

        return saved;
    }

    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    public Optional<Report> getReportById(Long id) {
        return reportRepository.findById(id);
    }

    public List<Report> getReportsByStatus(ReportStatus status) {
        return reportRepository.findByStatus(status);
    }

    public List<Report> getReportsByReporterId(Long reporterId) {
        return reportRepository.findByReporterId(reporterId);
    }

    public List<Report> getReportsByTargetId(Long targetId) {
        return reportRepository.findByTargetId(targetId);
    }

    public Report updateReport(Long id, Report report) {
        report.setId(id);
        return reportRepository.save(report);
    }

    public void deleteReport(Long id) {
        reportRepository.deleteById(id);
    }
}
