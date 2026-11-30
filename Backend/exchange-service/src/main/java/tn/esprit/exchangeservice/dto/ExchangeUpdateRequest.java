package tn.esprit.exchangeservice.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

/** All fields are optional: only the non-null ones are updated. */
public record ExchangeUpdateRequest(
        LocalDateTime proposedSlot,
        Boolean urgent,
        @PositiveOrZero Integer creditAmount
) {
}
