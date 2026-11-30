package tn.esprit.exchangeservice.dto;

import tn.esprit.exchangeservice.entity.ExchangeStatus;
import tn.esprit.exchangeservice.entity.ExchangeType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ExchangeResponse(
        UUID id,
        String listingId,
        UUID requesterId,
        UUID providerId,
        ExchangeType type,
        boolean urgent,
        ExchangeStatus status,
        LocalDateTime proposedSlot,
        int creditAmount,
        LocalDateTime createdAt,
        boolean requesterConfirmed,
        boolean providerConfirmed
) {
}
