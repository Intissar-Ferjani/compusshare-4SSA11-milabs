package com.campusshare.user.dto;

import com.campusshare.user.entity.Profile;
import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de réponse pour un utilisateur.
 * L'identifiant est l'UUID Keycloak, partagé par tous les microservices.
 */
public record UserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Role role,
        boolean verified,
        boolean active,
        LocalDateTime createdAt
) {
    /** Construit un UserResponse depuis une entité User. */
    public static UserResponse from(User user) {
        Profile profile = user.getProfile();
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                profile == null ? null : profile.getFirstName(),
                profile == null ? null : profile.getLastName(),
                user.getRole(),
                user.isVerified(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
