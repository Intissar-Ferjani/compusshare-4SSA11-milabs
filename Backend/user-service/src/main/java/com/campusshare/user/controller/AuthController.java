package com.campusshare.user.controller;

import com.campusshare.user.dto.AuthResponse;
import com.campusshare.user.dto.EmailRequest;
import com.campusshare.user.dto.LoginRequest;
import com.campusshare.user.dto.RefreshRequest;
import com.campusshare.user.dto.RegisterRequest;
import com.campusshare.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Inscription et connexion via Keycloak")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un compte ; un email de vérification est envoyé")
    public void register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter et obtenir un token Keycloak")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Obtenir un nouveau token à partir du refresh token")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/resend-verification")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Renvoyer l'email de vérification (un par minute au maximum)")
    public void resendVerification(@Valid @RequestBody EmailRequest request) {
        authService.resendVerificationEmail(request.email());
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Recevoir un lien pour choisir un nouveau mot de passe (un par minute au maximum)")
    public void forgotPassword(@Valid @RequestBody EmailRequest request) {
        authService.sendPasswordResetEmail(request.email());
    }
}
