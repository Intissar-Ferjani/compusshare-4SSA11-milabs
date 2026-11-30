package com.campusshare.user.controller;

import com.campusshare.user.dto.ProfileRequest;
import com.campusshare.user.dto.ProfileResponse;
import com.campusshare.user.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "Profiles", description = "Gestion des profils utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    // -------------------------------------------------------------------------
    // GET /api/profiles/me  — utilisateur connecté
    // -------------------------------------------------------------------------

    @GetMapping("/me")
    @Operation(summary = "Consulter son propre profil")
    public ResponseEntity<ProfileResponse> getMyProfile() {
        return ResponseEntity.ok(profileService.getMyProfile());
    }

    // -------------------------------------------------------------------------
    // PUT /api/profiles/me  — utilisateur connecté
    // -------------------------------------------------------------------------

    @PutMapping("/me")
    @Operation(summary = "Mettre à jour son propre profil")
    public ResponseEntity<ProfileResponse> updateMyProfile(
            @Valid @RequestBody ProfileRequest request) {

        return ResponseEntity.ok(profileService.updateMyProfile(request));
    }

    // -------------------------------------------------------------------------
    // GET /api/profiles  — ADMIN
    // -------------------------------------------------------------------------

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister tous les profils (ADMIN)")
    public ResponseEntity<List<ProfileResponse>> getAllProfiles() {
        return ResponseEntity.ok(profileService.getAllProfiles());
    }

    // -------------------------------------------------------------------------
    // GET /api/profiles/{userId}  — utilisateur authentifié
    // -------------------------------------------------------------------------

    @GetMapping("/{userId}")
    @Operation(summary = "Consulter le profil d'un utilisateur par son userId")
    public ResponseEntity<ProfileResponse> getProfileByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(profileService.getProfileByUserId(userId));
    }

    // -------------------------------------------------------------------------
    // PUT /api/profiles/{userId}  — ADMIN
    // -------------------------------------------------------------------------

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier le profil d'un utilisateur (ADMIN)")
    public ResponseEntity<ProfileResponse> updateProfileByUserId(
            @PathVariable Long userId,
            @Valid @RequestBody ProfileRequest request) {

        return ResponseEntity.ok(profileService.updateProfileByUserId(userId, request));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/profiles/{userId}  — ADMIN
    // -------------------------------------------------------------------------

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer le profil d'un utilisateur (ADMIN)")
    public ResponseEntity<Void> deleteProfileByUserId(@PathVariable Long userId) {
        profileService.deleteProfileByUserId(userId);
        return ResponseEntity.noContent().build();
    }
}
