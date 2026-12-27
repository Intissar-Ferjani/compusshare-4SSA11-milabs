package com.campusshare.user.dto;

import com.campusshare.user.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * DTO pour la modification d'un utilisateur.
 * Tous les champs sont optionnels (null = pas de modification).
 * Le propriétaire peut changer son email et son mot de passe, en donnant "currentPassword" ;
 * le rôle est réservé à l'ADMIN.
 */
public record UpdateUserRequest(

        @Email @Size(max = 255)
        String email,

        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
        String password,

        String currentPassword,

        Role role
) {}
