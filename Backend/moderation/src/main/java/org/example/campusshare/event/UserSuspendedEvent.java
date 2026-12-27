package org.example.campusshare.event;

import java.time.LocalDateTime;

public record UserSuspendedEvent(
        Long userId,
        Long reportId,
        Long adminId,
        String reason,
        LocalDateTime suspendedAt
) {
}
