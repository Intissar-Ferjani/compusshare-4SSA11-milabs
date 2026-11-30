package com.campusshare.user.dto;

import com.campusshare.user.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * DTO pour la modification d'un utilisateur.
 * Tous les champs sont optionnels (null = pas de modification).
 * Réservé à l'ADMIN pour changer l'email ou le rôle.
 */
public record UpdateUserRequest(

        @Email
        String email,

        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
        String password,

        Role role
) {}
