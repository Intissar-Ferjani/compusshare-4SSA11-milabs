package com.campusshare.user.service;

import com.campusshare.user.entity.User;
import com.campusshare.user.entity.VerificationToken;
import com.campusshare.user.exception.InvalidTokenException;
import com.campusshare.user.repository.UserRepository;
import com.campusshare.user.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationService {

    private final VerificationTokenRepository verificationTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createToken(User user) {
        String tokenValue = UUID.randomUUID().toString();

        VerificationToken token = VerificationToken.builder()
                .token(tokenValue)
                .user(user)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .used(false)
                .build();

        verificationTokenRepository.save(token);
    }

    @Transactional
    public void verify(String tokenValue) {
        VerificationToken token = verificationTokenRepository
                .findByToken(tokenValue)
                .orElseThrow(() -> new InvalidTokenException(tokenValue));

        if (token.isUsed()) {
            throw new InvalidTokenException(tokenValue);
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException(tokenValue);
        }

        User user = token.getUser();
        user.setVerified(true);
        user.setActive(true);
        userRepository.save(user);

        token.setUsed(true);
        verificationTokenRepository.save(token);
    }
}
