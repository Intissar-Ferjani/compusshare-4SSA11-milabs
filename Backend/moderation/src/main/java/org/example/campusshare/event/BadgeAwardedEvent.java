package org.example.campusshare.event;

import java.time.LocalDateTime;

public record BadgeAwardedEvent(
        Long userId,
        Long badgeId,
        String badgeName,
        String description,
        LocalDateTime awardedAt
) {
}
