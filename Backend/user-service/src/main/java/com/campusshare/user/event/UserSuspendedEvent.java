package com.campusshare.user.event;

import java.time.Instant;
import java.util.UUID;

/** Message publié par le service Réputation et modération : USER_SUSPENDED. */
public record UserSuspendedEvent(
        String eventType,
        UUID userId,
        String reason,
        Instant occurredAt
) {}
