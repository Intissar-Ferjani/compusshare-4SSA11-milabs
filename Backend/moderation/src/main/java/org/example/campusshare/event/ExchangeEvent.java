package org.example.campusshare.event;

import java.time.Instant;
import java.util.UUID;

public record ExchangeEvent(
        String eventType,
        UUID exchangeId,
        String listingId,
        UUID requesterId,
        UUID providerId,
        String type,
        Integer creditAmount,
        Instant occurredAt) {
}
