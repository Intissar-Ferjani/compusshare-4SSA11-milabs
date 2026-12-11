package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event produit quand un utilisateur est suspendu
 * Produit par: Moderation
 * Consommé par: User/Auth et Notification
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSuspendedEvent {
    private Long userId;
    private String reason;
    private Long moderatorId;
}
