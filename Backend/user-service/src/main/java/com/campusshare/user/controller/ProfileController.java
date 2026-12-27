package com.campusshare.user.controller;

import com.campusshare.user.dto.ProfileRequest;
import com.campusshare.user.dto.ProfileResponse;
import com.campusshare.user.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "Profiles", description = "Gestion des profils utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    @Operation(summary = "Consulter son propre profil")
    public ProfileResponse getMyProfile(Authentication authentication) {
        return profileService.getProfile(UUID.fromString(authentication.getName()));
    }

    @PutMapping("/me")
    @Operation(summary = "Créer ou mettre à jour son propre profil")
    public ProfileResponse saveMyProfile(Authentication authentication, @Valid @RequestBody ProfileRequest request) {
        return profileService.saveProfile(UUID.fromString(authentication.getName()), request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister tous les profils (ADMIN)")
    public List<ProfileResponse> getAllProfiles() {
        return profileService.getAllProfiles();
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Consulter le profil d'un utilisateur")
    public ProfileResponse getProfile(@PathVariable UUID userId) {
        return profileService.getProfile(userId);
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer ou modifier le profil d'un utilisateur (ADMIN)")
    public ProfileResponse saveProfile(@PathVariable UUID userId, @Valid @RequestBody ProfileRequest request) {
        return profileService.saveProfile(userId, request);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer le profil d'un utilisateur (ADMIN)")
    public void deleteProfile(@PathVariable UUID userId) {
        profileService.deleteProfile(userId);
    }
}
