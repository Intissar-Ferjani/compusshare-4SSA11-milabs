package tn.esprit.creditpaymentservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO matching the JSON returned by exchange-service GET /api/exchanges/{id}.
 */
public record ExchangeDto(
        UUID id,
        String listingId,
        UUID requesterId,
        UUID providerId,
        String type,
        boolean urgent,
        String status,
        LocalDateTime proposedSlot,
        int creditAmount,
        LocalDateTime createdAt,
        boolean requesterConfirmed,
        boolean providerConfirmed
) {}
