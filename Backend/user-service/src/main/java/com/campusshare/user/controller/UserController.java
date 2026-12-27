package com.campusshare.user.controller;

import com.campusshare.user.dto.UpdateUserRequest;
import com.campusshare.user.dto.UserResponse;
import com.campusshare.user.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Gestion des comptes utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Consulter son propre compte")
    public UserResponse getMe(Authentication authentication) {
        return userService.getUserById(UUID.fromString(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister tous les utilisateurs (ADMIN)")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE') or #id.toString() == authentication.name")
    @Operation(summary = "Consulter un compte (ADMIN, propriétaire ou autre microservice)")
    public UserResponse getUserById(@PathVariable UUID id) {
        return userService.getUserById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (#id.toString() == authentication.name and #request.role() == null)")
    @Operation(summary = "Modifier un compte (ADMIN ou propriétaire avec son mot de passe actuel ; rôle réservé à l'ADMIN)")
    public UserResponse updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request,
                                   Authentication authentication) {
        return userService.updateUser(id, request, UUID.fromString(authentication.getName()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activer ou désactiver un compte (ADMIN)")
    public UserResponse setUserStatus(@PathVariable UUID id, @RequestParam boolean active) {
        return userService.setUserStatus(id, active);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer définitivement un compte (ADMIN)")
    public void deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
    }
}
