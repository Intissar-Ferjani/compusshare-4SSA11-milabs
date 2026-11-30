package com.campusshare.user.dto;

import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;

import java.time.LocalDateTime;

/**
 * DTO de réponse pour un utilisateur.
 * Ne contient jamais passwordHash.
 */
public record UserResponse(
        Long id,
        String email,
        Role role,
        boolean verified,
        boolean active,
        LocalDateTime createdAt
) {
    /** Construit un UserResponse depuis une entité User. */
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.isVerified(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
