package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event reçu quand un utilisateur est vérifié
 * Produit par: User/Auth Service
 * Consommé par: Moderation (pour ajouter 10 crédits de bienvenue)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVerifiedEvent {
    private Long userId;
    private String email;
}
