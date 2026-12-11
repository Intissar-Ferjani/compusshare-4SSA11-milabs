package tn.esprit.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserSuspendedEventDto(
        Long userId,
        Long reportId,
        Long adminId,
        String reason
) {
}
