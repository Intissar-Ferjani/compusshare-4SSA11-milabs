package tn.esprit.exchangeservice.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record AvailabilityRequest(
        @NotNull UUID userId,
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end
) {
}
