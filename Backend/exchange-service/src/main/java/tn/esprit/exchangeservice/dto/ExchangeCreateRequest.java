package tn.esprit.exchangeservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import tn.esprit.exchangeservice.entity.ExchangeType;

import java.time.LocalDateTime;
import java.util.UUID;

/** The requester is taken from the X-User-Id header, not from the body. */
public record ExchangeCreateRequest(
        @NotBlank String listingId,
        @NotNull UUID providerId,
        @NotNull ExchangeType type,
        boolean urgent,
        LocalDateTime proposedSlot,
        @PositiveOrZero int creditAmount
) {
}
