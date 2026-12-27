package tn.esprit.exchangeservice.client.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserDto(
        UUID id,
        String email,
        String role,
        boolean verified,
        boolean active,
        LocalDateTime createdAt
) {}
