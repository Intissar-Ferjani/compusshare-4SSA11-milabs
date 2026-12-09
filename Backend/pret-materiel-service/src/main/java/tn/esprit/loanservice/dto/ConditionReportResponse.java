package tn.esprit.loanservice.dto;

import tn.esprit.loanservice.entity.ConditionReport;
import tn.esprit.loanservice.entity.ReportPhase;
import java.time.LocalDateTime;
import java.util.UUID;

public record ConditionReportResponse(UUID id, UUID loanId, ReportPhase phase, String notes, String photoUrl, LocalDateTime createdAt) {
    public static ConditionReportResponse from(ConditionReport r){return new ConditionReportResponse(r.getId(),r.getLoan().getId(),r.getPhase(),r.getNotes(),r.getPhotoUrl(),r.getCreatedAt());}
}
