package com.campusshare.user.dto;

import com.campusshare.user.entity.Profile;

import java.util.UUID;

/**
 * DTO de réponse pour un profil utilisateur.
 * Évite la sérialisation directe de l'entité JPA (relation lazy User).
 */
public record ProfileResponse(
        Long id,
        UUID userId,
        String firstName,
        String lastName,
        String university,
        String field,
        String level,
        String bio
) {
    /** Construit un ProfileResponse depuis une entité Profile. */
    public static ProfileResponse from(Profile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getUser() != null ? profile.getUser().getId() : null,
                profile.getFirstName(),
                profile.getLastName(),
                profile.getUniversity(),
                profile.getField(),
                profile.getLevel(),
                profile.getBio()
        );
    }
}
