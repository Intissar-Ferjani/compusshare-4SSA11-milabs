package org.example.campusshare.event;

import java.time.LocalDateTime;

public record ExchangeConfirmedEvent(
        Long exchangeId,
        String exchangeUuid,
        Long requesterId,
        Long providerId,
        LocalDateTime confirmedAt
) {
}
