package org.example.campusshare.client.dto;

public record CreateNotificationDto(
        String userId,
        String channel,
        String type,
        String content
) {
}
