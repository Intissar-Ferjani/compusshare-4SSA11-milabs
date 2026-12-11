package tn.esprit.loanservice.dto;

import jakarta.validation.constraints.Size;

public record ConditionReportDetailsRequest(@Size(max=1000) String notes, @Size(max=2048) String photoUrl) {}
