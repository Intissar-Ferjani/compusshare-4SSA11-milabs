package tn.esprit.loanservice.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record CreateLoanRequest(@NotNull UUID exchangeId, @NotNull UUID listingId, @NotNull UUID borrowerId,
                                @NotNull UUID lenderId, LocalDate dueDate) {}
