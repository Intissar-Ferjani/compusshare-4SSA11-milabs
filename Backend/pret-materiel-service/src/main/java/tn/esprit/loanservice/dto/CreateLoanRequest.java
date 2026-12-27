package tn.esprit.loanservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

/** listingId est une chaîne : catalogue (MongoDB) génère des ObjectId, pas des UUID. */
public record CreateLoanRequest(@NotNull UUID exchangeId, @NotBlank @Size(max = 36) String listingId, @NotNull UUID borrowerId,
                                @NotNull UUID lenderId, LocalDate dueDate) {}
