package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event reçu quand un utilisateur s'inscrit
 * Produit par: User/Auth Service
 * Consommé par: Moderation (pour créer le ReputationScore initial)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisteredEvent {
    private Long userId;
    private String email;
    private String username;
}
