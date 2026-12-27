package com.campusshare.user.dto;

import com.campusshare.user.entity.Role;

/**
 * Réponse de connexion. "token" est l'access token Keycloak, à envoyer dans
 * l'en-tête Authorization ; "refreshToken" sert à en obtenir un nouveau.
 */
public record AuthResponse(
        String token,
        String refreshToken,
        long expiresIn,
        String email,
        Role role
) {}
