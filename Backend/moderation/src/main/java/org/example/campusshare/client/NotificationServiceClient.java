package org.example.campusshare.client;

import org.example.campusshare.client.dto.CreateNotificationDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationServiceClient {

    @PostMapping("/api/notifications")
    void createNotification(@RequestBody CreateNotificationDto request);
}
