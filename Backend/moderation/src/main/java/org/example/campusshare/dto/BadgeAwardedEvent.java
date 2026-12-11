package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event produit quand un badge est attribué
 * Produit par: Moderation
 * Consommé par: Notification
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BadgeAwardedEvent {
    private Long userId;
    private Long badgeId;
    private String badgeName;
    private String badgeDescription;
}
