package tn.esprit.loanservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.loanservice.entity.ReportPhase;

public record ConditionReportRequest(@NotNull ReportPhase phase, @Size(max=1000) String notes,
                                     @Size(max=2048) String photoUrl) {}
