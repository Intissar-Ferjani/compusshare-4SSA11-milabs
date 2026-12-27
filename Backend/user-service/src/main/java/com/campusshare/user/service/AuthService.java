package com.campusshare.user.service;

import com.campusshare.user.dto.AuthResponse;
import com.campusshare.user.dto.LoginRequest;
import com.campusshare.user.dto.RegisterRequest;
import com.campusshare.user.entity.Profile;
import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;
import com.campusshare.user.exception.EmailAlreadyUsedException;
import com.campusshare.user.event.UserEventPublisher;
import com.campusshare.user.keycloak.KeycloakClient;
import com.campusshare.user.keycloak.KeycloakTokens;
import com.campusshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    /** Délai minimum entre deux emails demandés pour un même compte. */
    private static final Duration EMAIL_DELAY = Duration.ofMinutes(1);

    private final UserRepository userRepository;
    private final KeycloakClient keycloakClient;
    private final AccountSyncService accountSyncService;
    private final JwtDecoder jwtDecoder;
    private final UserEventPublisher eventPublisher;

    /** Crée le compte dans Keycloak et en base, puis envoie l'email de vérification. */
    @Transactional
    public void register(RegisterRequest request) {
        String email = UserService.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        UUID id = keycloakClient.createUser(
                email, request.password(), request.firstName(), request.lastName());
        try {
            User user = userRepository.saveAndFlush(newUser(id, email, request));
            keycloakClient.sendVerificationEmail(id);
            eventPublisher.publishRegistered(user);
        } catch (RuntimeException ex) {
            // La transaction annule la base ; Keycloak doit être annulé à la main.
            try {
                keycloakClient.deleteUser(id);
            } catch (RuntimeException cleanupFailure) {
                ex.addSuppressed(cleanupFailure);
            }
            throw ex;
        }
    }

    public AuthResponse login(LoginRequest request) {
        return toResponse(keycloakClient.login(
                UserService.normalizeEmail(request.email()), request.password()));
    }

    public AuthResponse refresh(String refreshToken) {
        return toResponse(keycloakClient.refresh(refreshToken));
    }

    /** Ne dit jamais si le compte existe. */
    public void resendVerificationEmail(String email) {
        findEmailRecipient(email)
                .filter(user -> !user.isVerified())
                .filter(this::reserveEmail)
                .ifPresent(user -> keycloakClient.sendVerificationEmail(user.getId()));
    }

    /** Ne dit jamais si le compte existe. */
    public void sendPasswordResetEmail(String email) {
        findEmailRecipient(email)
                .filter(this::reserveEmail)
                .ifPresent(user -> keycloakClient.sendPasswordResetEmail(user.getId()));
    }

    private Optional<User> findEmailRecipient(String email) {
        return userRepository.findByEmail(UserService.normalizeEmail(email)).filter(User::isActive);
    }

    private boolean reserveEmail(User user) {
        Instant now = Instant.now();
        return userRepository.reserveEmailRequest(user.getId(), now, now.minus(EMAIL_DELAY)) == 1;
    }

    private AuthResponse toResponse(KeycloakTokens tokens) {
        User user = accountSyncService.resolve(jwtDecoder.decode(tokens.accessToken()));
        return new AuthResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.expiresIn(),
                user.getEmail(),
                user.getRole());
    }

    private static User newUser(UUID id, String email, RegisterRequest request) {
        User user = User.builder()
                .id(id)
                .email(email)
                .role(Role.USER)
                .verified(false)
                .active(true)
                .build();
        user.setProfile(Profile.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .university(request.university())
                .field(request.field())
                .level(request.level())
                .user(user)
                .build());
        return user;
    }
}
