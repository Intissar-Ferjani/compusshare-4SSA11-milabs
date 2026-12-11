package org.example.campusshare.event;

import java.time.LocalDateTime;

public record ReportSubmittedEvent(
        Long reportId,
        Long reporterId,
        String targetType,
        Long targetId,
        String reason,
        LocalDateTime createdAt
) {
}
