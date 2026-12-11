package org.example.campusshare.client.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ExchangeSummaryDto(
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
) {
}
