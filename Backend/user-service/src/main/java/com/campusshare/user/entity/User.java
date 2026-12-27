package com.campusshare.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Compte CampusShare. Le mot de passe n'est jamais stocké ici : il appartient à Keycloak.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /** Identifiant de l'utilisateur dans Keycloak (claim "sub" du token). */
    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean verified;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de la dernière modification de l'email, du rôle ou de la vérification.
     * Un token émis avant cette date ne peut pas écraser ces valeurs.
     */
    @Column(nullable = false)
    private Instant identityUpdatedAt;

    /** Première vérification de l'email : UserVerified n'est publié qu'une fois (crédits de bienvenue). */
    @Column(updatable = false)
    private Instant firstVerifiedAt;

    /** Dernier email demandé sans être connecté (vérification, mot de passe oublié). */
    @Column(updatable = false)
    private Instant lastEmailRequestAt;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Profile profile;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (identityUpdatedAt == null) {
            identityUpdatedAt = Instant.now();
        }
    }
}
