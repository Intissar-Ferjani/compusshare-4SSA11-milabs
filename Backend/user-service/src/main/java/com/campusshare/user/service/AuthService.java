
package com.campusshare.user.service;

import com.campusshare.user.dto.AuthResponse;
import com.campusshare.user.dto.LoginRequest;
import com.campusshare.user.dto.RegisterRequest;
import com.campusshare.user.entity.Profile;
import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;
import com.campusshare.user.event.UserRegisteredEvent;
import com.campusshare.user.exception.EmailAlreadyUsedException;
import com.campusshare.user.repository.UserRepository;
import com.campusshare.user.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final VerificationService verificationService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .verified(false)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        Profile profile = Profile.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .university(request.university())
                .field(request.field())
                .level(request.level())
                .user(user)
                .build();

        user.setProfile(profile);

        User savedUser = userRepository.save(user);

        verificationService.createToken(savedUser);

        // Publier l'événement d'inscription après le commit de la transaction
        eventPublisher.publishEvent(new UserRegisteredEvent(savedUser.getId(), savedUser.getEmail()));
    }

    public AuthResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Email ou mot de passe incorrect"
                        )
                );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException(
                    "Email ou mot de passe incorrect"
            );
        }

        if (!user.isActive()) {
            throw new BadCredentialsException(
                    "Compte désactivé"
            );
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                user.getEmail(),
                user.getRole()
        );
    }
}
