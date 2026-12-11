package tn.esprit.notificationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.notificationservice.enums.NotificationChannel;

public record CreateNotificationRequest(
        @NotBlank String userId,
        @NotNull NotificationChannel channel,
        @NotBlank @Size(max=100) String type,
        @NotBlank String content
) {}
