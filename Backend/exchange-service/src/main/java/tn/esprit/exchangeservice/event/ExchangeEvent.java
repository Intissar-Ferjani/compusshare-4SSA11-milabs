package tn.esprit.exchangeservice.event;

import java.time.Instant;
import java.util.UUID;

public record ExchangeEvent(
        String eventType,      // EXCHANGE_REQUESTED, EXCHANGE_ACCEPTED, ...
        UUID exchangeId,
        String listingId,
        UUID requesterId,
        UUID providerId,
        String type,           // e.g. "LOAN" (use exchange.getType().name())
        Integer creditAmount,  // change to your entity's real type
        Instant occurredAt
) {}