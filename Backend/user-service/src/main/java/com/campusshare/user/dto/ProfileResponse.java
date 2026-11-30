package com.campusshare.user.dto;

import com.campusshare.user.entity.Profile;

/**
 * DTO de réponse pour un profil utilisateur.
 * Évite la sérialisation directe de l'entité JPA (relation lazy User).
 */
public record ProfileResponse(
        Long id,
        Long userId,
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
