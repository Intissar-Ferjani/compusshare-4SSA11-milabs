package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event produit quand un signalement est soumis
 * Produit par: Moderation
 * Consommé par: Notification (pour alerter l'admin)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportSubmittedEvent {
    private Long reportId;
    private Long reporterId;
    private String targetType;
    private Long targetId;
    private String reason;
}
