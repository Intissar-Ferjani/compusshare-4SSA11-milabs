package com.campusshare.user.service;

import com.campusshare.user.dto.ProfileRequest;
import com.campusshare.user.dto.ProfileResponse;
import com.campusshare.user.entity.Profile;
import com.campusshare.user.entity.User;
import com.campusshare.user.exception.ResourceNotFoundException;
import com.campusshare.user.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserService userService;

    // -------------------------------------------------------------------------
    // Endpoints orientés "utilisateur connecté"
    // -------------------------------------------------------------------------

    /**
     * Retourne le profil de l'utilisateur actuellement authentifié.
     */
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile() {
        User current = userService.getCurrentUser();
        Profile profile = profileRepository.findByUserId(current.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile", current.getId()));
        return ProfileResponse.from(profile);
    }

    /**
     * Met à jour le profil de l'utilisateur actuellement authentifié.
     */
    @Transactional
    public ProfileResponse updateMyProfile(ProfileRequest request) {
        User current = userService.getCurrentUser();
        Profile profile = profileRepository.findByUserId(current.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile", current.getId()));

        applyRequest(profile, request);
        return ProfileResponse.from(profileRepository.save(profile));
    }

    // -------------------------------------------------------------------------
    // Endpoints par userId (accessibles à tous les utilisateurs authentifiés)
    // -------------------------------------------------------------------------

    /**
     * Retourne le profil d'un utilisateur par son identifiant.
     */
    @Transactional(readOnly = true)
    public ProfileResponse getProfileByUserId(Long userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile", userId));
        return ProfileResponse.from(profile);
    }

    // -------------------------------------------------------------------------
    // Endpoints ADMIN
    // -------------------------------------------------------------------------

    /**
     * Retourne la liste de tous les profils (ADMIN).
     */
    @Transactional(readOnly = true)
    public List<ProfileResponse> getAllProfiles() {
        return profileRepository.findAll()
                .stream()
                .map(ProfileResponse::from)
                .toList();
    }

    /**
     * Met à jour le profil d'un utilisateur par son userId (ADMIN).
     */
    @Transactional
    public ProfileResponse updateProfileByUserId(Long userId, ProfileRequest request) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile", userId));

        applyRequest(profile, request);
        return ProfileResponse.from(profileRepository.save(profile));
    }

    /**
     * Supprime le profil d'un utilisateur par son userId (ADMIN).
     * Note : la cascade User → Profile (CascadeType.ALL) gère la suppression
     * automatique lors de la suppression de l'entité User. Cette méthode
     * permet une suppression isolée du profil sans toucher au compte.
     */
    @Transactional
    public void deleteProfileByUserId(Long userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile", userId));

        // Découple la relation bidirectionnelle avant suppression
        User user = profile.getUser();
        if (user != null) {
            user.setProfile(null);
        }
        profileRepository.delete(profile);
    }

    // -------------------------------------------------------------------------
    // Helper privé
    // -------------------------------------------------------------------------

    private void applyRequest(Profile profile, ProfileRequest request) {
        if (request.firstName() != null) profile.setFirstName(request.firstName());
        if (request.lastName()  != null) profile.setLastName(request.lastName());
        if (request.university() != null) profile.setUniversity(request.university());
        if (request.field()     != null) profile.setField(request.field());
        if (request.level()     != null) profile.setLevel(request.level());
        if (request.bio()       != null) profile.setBio(request.bio());
    }
}
