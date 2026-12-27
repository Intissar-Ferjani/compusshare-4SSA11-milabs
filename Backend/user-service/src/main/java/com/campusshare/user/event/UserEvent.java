package com.campusshare.user.event;

import java.time.Instant;
import java.util.UUID;

/** Message publié par user-service : USER_REGISTERED ou USER_VERIFIED. */
public record UserEvent(
        String eventType,
        UUID userId,
        String email,
        String firstName,
        String lastName,
        Instant occurredAt
) {}
