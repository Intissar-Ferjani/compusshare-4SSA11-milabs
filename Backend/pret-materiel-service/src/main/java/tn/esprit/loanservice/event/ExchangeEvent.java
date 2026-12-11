package tn.esprit.loanservice.event;

import java.time.Instant;
import java.util.UUID;

public record ExchangeEvent(
        String eventType,
        UUID exchangeId,
        String listingId,
        UUID requesterId,
        UUID providerId,
        String type,
        int creditAmount,
        Instant occurredAt) {
}