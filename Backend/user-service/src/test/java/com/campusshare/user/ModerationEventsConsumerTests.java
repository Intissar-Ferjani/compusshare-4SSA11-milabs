package com.campusshare.user;

import com.campusshare.user.consumer.ModerationEventsConsumer;
import com.campusshare.user.dto.UserSuspendedEventDto;
import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;
import com.campusshare.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModerationEventsConsumerTests {

    @Mock
    private UserRepository userRepository;

    @Test
    void suspendsActiveUserAndIgnoresAlreadySuspendedDuplicate() {
        ModerationEventsConsumer consumer = new ModerationEventsConsumer(userRepository);

        User activeUser = User.builder()
                .id(5L)
                .email("user5@campusshare.tn")
                .passwordHash("hash")
                .role(Role.USER)
                .active(true)
                .verified(true)
                .build();

        when(userRepository.findById(5L)).thenReturn(Optional.of(activeUser));

        consumer.handleUserSuspended(new UserSuspendedEventDto(5L, 1L, 1L, "Abus"));
        assertFalse(activeUser.isActive());
        verify(userRepository).save(activeUser);

        // Deuxième événement dupliqué sur utilisateur déjà suspendu : ne doit pas re-sauvegarder
        consumer.handleUserSuspended(new UserSuspendedEventDto(5L, 1L, 1L, "Abus"));
        verify(userRepository, org.mockito.Mockito.times(1)).save(activeUser);
        verify(userRepository, never()).deleteById(5L);
    }
}
