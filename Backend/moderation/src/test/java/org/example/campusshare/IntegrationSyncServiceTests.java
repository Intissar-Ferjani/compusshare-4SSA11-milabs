package org.example.campusshare;

import org.example.campusshare.client.ExchangeServiceClient;
import org.example.campusshare.client.NotificationServiceClient;
import org.example.campusshare.client.UserServiceClient;
import org.example.campusshare.client.dto.CreateNotificationDto;
import org.example.campusshare.client.dto.UserSummaryDto;
import org.example.campusshare.service.IntegrationSyncService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntegrationSyncServiceTests {

    @Mock private UserServiceClient userServiceClient;
    @Mock private NotificationServiceClient notificationServiceClient;
    @Mock private ExchangeServiceClient exchangeServiceClient;

    private IntegrationSyncService syncService;

    @BeforeEach
    void setUp() {
        syncService = new IntegrationSyncService(userServiceClient, notificationServiceClient, exchangeServiceClient);
        ReflectionTestUtils.setField(syncService, "strictUserCheck", false);
        ReflectionTestUtils.setField(syncService, "notifyViaFeign", true);
        ReflectionTestUtils.setField(syncService, "suspendUserViaFeign", true);
    }

    @Test
    void verifyUserActiveRejectsSuspendedUser() {
        when(userServiceClient.getUserById(5L)).thenReturn(
                new UserSummaryDto(5L, "user@campusshare.tn", "USER", true, false, LocalDateTime.now()));

        assertThatThrownBy(() -> syncService.verifyUserActive(5L, "destinataire"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("suspendu");
    }

    @Test
    void verifyUserActiveAllowsActiveUser() {
        when(userServiceClient.getUserById(1L)).thenReturn(
                new UserSummaryDto(1L, "ok@campusshare.tn", "USER", true, true, LocalDateTime.now()));

        syncService.verifyUserActive(1L, "auteur");
        verify(userServiceClient).getUserById(1L);
    }

    @Test
    void suspendAndNotifyCallOpenFeignClients() {
        syncService.suspendUser(5L);
        syncService.sendNotification(5L, "USER_SUSPENDED", "Compte suspendu");

        verify(userServiceClient).setUserStatus(5L, false);
        verify(notificationServiceClient).createNotification(any(CreateNotificationDto.class));
    }
}
