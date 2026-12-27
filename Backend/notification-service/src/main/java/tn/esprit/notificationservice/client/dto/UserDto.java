package tn.esprit.notificationservice.client.dto;

import java.time.LocalDateTime;

public record UserDto(
        Long id,
        String email,
        String role,
        boolean verified,
        boolean active,
        LocalDateTime createdAt
) {}
