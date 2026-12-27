package org.example.campusshare.client.dto;

import java.time.LocalDateTime;

public record UserSummaryDto(
        Long id,
        String email,
        String role,
        boolean verified,
        boolean active,
        LocalDateTime createdAt
) {
}
