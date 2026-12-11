package tn.esprit.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BadgeAwardedEventDto(
        Long userId,
        Long badgeId,
        String badgeName,
        String description
) {
}
