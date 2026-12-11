package tn.esprit.notificationservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tn.esprit.notificationservice.consumer.ModerationNotificationConsumer;
import tn.esprit.notificationservice.dto.BadgeAwardedEventDto;
import tn.esprit.notificationservice.dto.CreateNotificationRequest;
import tn.esprit.notificationservice.dto.ReportSubmittedEventDto;
import tn.esprit.notificationservice.dto.UserSuspendedEventDto;
import tn.esprit.notificationservice.enums.NotificationChannel;
import tn.esprit.notificationservice.service.NotificationService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ModerationNotificationConsumerTests {

    @Mock
    private NotificationService notificationService;

    @Test
    void consumesModerationEventsAndCreatesNotifications() {
        ModerationNotificationConsumer consumer = new ModerationNotificationConsumer(notificationService);
        ReflectionTestUtils.setField(consumer, "defaultAdminId", "1");

        consumer.handleBadgeAwarded(new BadgeAwardedEventDto(2L, 10L, "Premier Avis", "1 avis"));
        consumer.handleReportSubmitted(new ReportSubmittedEventDto(5L, 1L, "USER", 2L, "Spam"));
        consumer.handleUserSuspended(new UserSuspendedEventDto(2L, 5L, 1L, "Abus"));

        ArgumentCaptor<CreateNotificationRequest> captor = ArgumentCaptor.forClass(CreateNotificationRequest.class);
        verify(notificationService, org.mockito.Mockito.times(3)).create(captor.capture());

        var requests = captor.getAllValues();
        assertEquals("2", requests.get(0).userId());
        assertEquals(NotificationChannel.PUSH, requests.get(0).channel());
        assertEquals("BADGE_AWARDED", requests.get(0).type());
        assertTrue(requests.get(0).content().contains("Premier Avis"));

        assertEquals("1", requests.get(1).userId());
        assertEquals("REPORT_SUBMITTED", requests.get(1).type());

        assertEquals("2", requests.get(2).userId());
        assertEquals("USER_SUSPENDED", requests.get(2).type());
    }
}
