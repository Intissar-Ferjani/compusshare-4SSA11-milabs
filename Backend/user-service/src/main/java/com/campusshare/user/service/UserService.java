package com.campusshare.user.service;

import com.campusshare.user.dto.UpdateUserRequest;
import com.campusshare.user.dto.UserResponse;
import com.campusshare.user.entity.User;
import com.campusshare.user.exception.EmailAlreadyUsedException;
import com.campusshare.user.exception.ResourceNotFoundException;
import com.campusshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // -------------------------------------------------------------------------
    // Utilitaire interne : résout l'utilisateur connecté depuis le SecurityContext
    // -------------------------------------------------------------------------

    /**
     * Retourne l'entité User de l'utilisateur actuellement authentifié.
     * L'email est lu depuis le principal Spring Security, chargé par CustomUserDetailsService.
     */
    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User", -1L));
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    /** Retourne la liste de tous les utilisateurs (ADMIN). */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    /** Retourne un utilisateur par son identifiant. */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return UserResponse.from(user);
    }

    /**
     * Met à jour les champs d'un utilisateur (ADMIN ou propriétaire du compte).
     * Seuls les champs non-null dans la requête sont modifiés.
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (request.email() != null && !request.email().isBlank()) {
            String newEmail = request.email().trim().toLowerCase();
            if (!newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new EmailAlreadyUsedException(newEmail);
            }
            user.setEmail(newEmail);
        }

        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        if (request.role() != null) {
            user.setRole(request.role());
        }

        return UserResponse.from(userRepository.save(user));
    }

    /**
     * Active ou désactive un compte utilisateur (ADMIN).
     *
     * @param id     identifiant de l'utilisateur
     * @param active true pour activer, false pour désactiver
     */
    @Transactional
    public UserResponse setUserStatus(Long id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setActive(active);
        return UserResponse.from(userRepository.save(user));
    }

    /**
     * Supprime définitivement un compte utilisateur et son profil associé (ADMIN).
     * La cascade CascadeType.ALL sur User.profile assure la suppression du profil.
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Retourne les informations du compte connecté.
     */
    @Transactional(readOnly = true)
    public UserResponse getMe() {
        return UserResponse.from(getCurrentUser());
    }
}
