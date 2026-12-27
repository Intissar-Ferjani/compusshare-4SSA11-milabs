package com.campusshare.user.keycloak;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Réponse de l'endpoint "token" de Keycloak. */
public record KeycloakTokens(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("expires_in") long expiresIn
) {}
