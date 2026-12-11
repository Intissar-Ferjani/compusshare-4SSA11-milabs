package com.campusshare.user.controller;

import com.campusshare.user.dto.UpdateUserRequest;
import com.campusshare.user.dto.UserResponse;
import com.campusshare.user.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Gestion des comptes utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    // -------------------------------------------------------------------------
    // GET /api/users/me  — utilisateur connecté
    // -------------------------------------------------------------------------

    @GetMapping("/me")
    @Operation(summary = "Consulter son propre compte")
    public ResponseEntity<UserResponse> getMe() {
        return ResponseEntity.ok(userService.getMe());
    }

    // -------------------------------------------------------------------------
    // GET /api/users  — ADMIN
    // -------------------------------------------------------------------------

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister tous les utilisateurs (ADMIN)")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // -------------------------------------------------------------------------
    // GET /api/users/{id}  — ADMIN ou propriétaire
    // -------------------------------------------------------------------------

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un utilisateur par son identifiant")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // -------------------------------------------------------------------------
    // PUT /api/users/{id}  — ADMIN ou propriétaire
    // -------------------------------------------------------------------------

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur (email, mot de passe, rôle)")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    // -------------------------------------------------------------------------
    // PATCH /api/users/{id}/status  — ADMIN ou appel inter-service modération
    // -------------------------------------------------------------------------

    @PatchMapping("/{id}/status")
    @Operation(summary = "Activer ou désactiver un compte (ADMIN ou modération)")
    public ResponseEntity<UserResponse> setUserStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(userService.setUserStatus(id, active));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/users/{id}  — ADMIN
    // -------------------------------------------------------------------------

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer définitivement un utilisateur (ADMIN)")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
