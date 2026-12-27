package com.campusshare.user.service;

import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;
import com.campusshare.user.event.UserEventPublisher;
import com.campusshare.user.keycloak.KeycloakClient;
import com.campusshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Relie un token Keycloak au compte local correspondant. */
@Service
@RequiredArgsConstructor
public class AccountSyncService {

    private final UserRepository userRepository;
    private final KeycloakClient keycloakClient;
    private final UserEventPublisher eventPublisher;

    /**
     * Retourne le compte local du token, en le créant s'il n'existe que dans Keycloak
     * (cas du premier administrateur).
     */
    public User resolve(Jwt jwt) {
        if (jwt.getClaimAsString("email") == null) {
            throw new InvalidBearerTokenException("Ce token n'appartient pas à un utilisateur");
        }
        UUID id = UUID.fromString(jwt.getSubject());
        User user = userRepository.findById(id).orElseGet(() -> provision(id, jwt));
        if (!user.isActive()) {
            throw new DisabledException("Compte désactivé");
        }
        if (jwt.getIssuedAt().isAfter(user.getIdentityUpdatedAt())) {
            user = refreshIdentity(user, jwt);
        }
        announceFirstVerification(user);
        return user;
    }

    /** L'email est vérifié dans Keycloak : on l'apprend par le premier token qui suit. */
    private void announceFirstVerification(User user) {
        if (user.isVerified() && user.getFirstVerifiedAt() == null
                && userRepository.markFirstVerification(user.getId(), Instant.now()) == 1) {
            eventPublisher.publishVerified(user);
        }
    }

    private User provision(UUID id, Jwt jwt) {
        // Un compte supprimé ne doit pas renaître grâce à un token encore valide.
        if (!keycloakClient.isEnabled(id)) {
            throw new InvalidBearerTokenException("Compte Keycloak supprimé ou désactivé");
        }
        try {
            User user = userRepository.saveAndFlush(User.builder()
                    .id(id)
                    .email(jwt.getClaimAsString("email"))
                    .role(roleOf(jwt))
                    .verified(isEmailVerified(jwt))
                    .active(true)
                    .identityUpdatedAt(jwt.getIssuedAt())
                    .build());
            eventPublisher.publishRegistered(user);
            return user;
        } catch (DataIntegrityViolationException ex) {
            // Une requête simultanée vient peut-être de créer le même compte.
            return userRepository.findById(id).orElseThrow(() ->
                    new InvalidBearerTokenException("Email déjà lié à un autre compte", ex));
        }
    }

    /** Reporte les changements faits directement dans Keycloak. */
    private User refreshIdentity(User user, Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        Role role = roleOf(jwt);
        boolean verified = isEmailVerified(jwt);
        if (email.equals(user.getEmail()) && role == user.getRole() && verified == user.isVerified()) {
            return user;
        }
        user.setEmail(email);
        user.setRole(role);
        user.setVerified(verified);
        user.setIdentityUpdatedAt(jwt.getIssuedAt());
        return userRepository.save(user);
    }

    private static boolean isEmailVerified(Jwt jwt) {
        return Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"));
    }

    private static Role roleOf(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        boolean admin = realmAccess != null
                && realmAccess.get("roles") instanceof List<?> roles
                && roles.contains(Role.ADMIN.name());
        return admin ? Role.ADMIN : Role.USER;
    }
}
