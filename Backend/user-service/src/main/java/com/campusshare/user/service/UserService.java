package com.campusshare.user.service;

import com.campusshare.user.dto.UpdateUserRequest;
import com.campusshare.user.dto.UserResponse;
import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;
import com.campusshare.user.exception.EmailAlreadyUsedException;
import com.campusshare.user.exception.InvalidRequestException;
import com.campusshare.user.exception.LastAdminException;
import com.campusshare.user.exception.ResourceNotFoundException;
import com.campusshare.user.keycloak.KeycloakClient;
import com.campusshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Gestion des comptes. Chaque écriture est d'abord validée en base, puis envoyée à
 * Keycloak : si Keycloak échoue, la transaction locale est annulée.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final KeycloakClient keycloakClient;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        return UserResponse.from(findUser(id));
    }

    /**
     * Modifie uniquement les champs présents dans la requête. Celui qui change son propre email
     * ou mot de passe doit donner le mot de passe actuel : un token volé ne suffit pas.
     */
    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request, UUID callerId) {
        User user = findUser(id);
        String newEmail = request.email() == null || request.email().isBlank()
                ? user.getEmail()
                : normalizeEmail(request.email());
        boolean emailChanged = !newEmail.equals(user.getEmail());
        boolean roleChanged = request.role() != null && request.role() != user.getRole();

        if (id.equals(callerId) && (emailChanged || request.password() != null)) {
            checkCurrentPassword(user, request.currentPassword());
        }
        if (roleChanged && request.role() != Role.ADMIN) {
            checkNotLastAdmin(user);
        }

        if (emailChanged) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new EmailAlreadyUsedException(newEmail);
            }
            user.setEmail(newEmail);
            user.setVerified(false);
        }
        if (roleChanged) {
            user.setRole(request.role());
        }
        if (emailChanged || roleChanged) {
            user.setIdentityUpdatedAt(Instant.now());
            userRepository.saveAndFlush(user);
        }

        if (emailChanged) {
            keycloakClient.updateEmail(id, newEmail);
            keycloakClient.sendVerificationEmail(id);
        }
        if (roleChanged) {
            keycloakClient.setRole(id, request.role());
        }
        if (request.password() != null) {
            keycloakClient.resetPassword(id, request.password());
            keycloakClient.logout(id);
        }
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse setUserStatus(UUID id, boolean active) {
        User user = findUser(id);
        if (!active) {
            checkNotLastAdmin(user);
        }
        user.setActive(active);
        userRepository.saveAndFlush(user);

        keycloakClient.setEnabled(id, active);
        if (!active) {
            keycloakClient.logout(id);
        }
        return UserResponse.from(user);
    }

    /** Supprime le compte et son profil, en base et dans Keycloak. */
    @Transactional
    public void deleteUser(UUID id) {
        User user = findUser(id);
        checkNotLastAdmin(user);
        userRepository.delete(user);
        userRepository.flush();
        keycloakClient.deleteUser(id);
    }

    private void checkCurrentPassword(User user, String currentPassword) {
        if (currentPassword == null || currentPassword.isBlank()) {
            throw new InvalidRequestException("Le mot de passe actuel est obligatoire");
        }
        if (!keycloakClient.isPasswordValid(user.getEmail(), currentPassword)) {
            throw new InvalidRequestException("Mot de passe actuel incorrect");
        }
    }

    private void checkNotLastAdmin(User user) {
        if (user.getRole() != Role.ADMIN || !user.isActive()) {
            return;
        }
        boolean otherAdmin = userRepository.findByRoleAndActiveTrueOrderById(Role.ADMIN).stream()
                .anyMatch(admin -> !admin.getId().equals(user.getId()));
        if (!otherAdmin) {
            throw new LastAdminException();
        }
    }

    User findUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }

    static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
