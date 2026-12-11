package tn.esprit.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReportSubmittedEventDto(
        Long reportId,
        Long reporterId,
        String targetType,
        Long targetId,
        String reason
) {
}
