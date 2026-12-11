package tn.esprit.exchangeservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AvailabilityResponse(
        UUID id,
        UUID userId,
        LocalDateTime start,
        LocalDateTime end
) {
}
