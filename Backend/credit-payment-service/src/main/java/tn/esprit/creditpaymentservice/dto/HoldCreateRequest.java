package tn.esprit.creditpaymentservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record HoldCreateRequest(
        @NotNull UUID exchangeId,
        @NotNull UUID userId,
        @Min(1) int amount
) {}
