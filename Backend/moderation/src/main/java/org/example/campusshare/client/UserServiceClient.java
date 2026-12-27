package org.example.campusshare.client;

import org.example.campusshare.client.dto.UserSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/api/users/{id}")
    UserSummaryDto getUserById(@PathVariable("id") Long id);

    @PatchMapping("/api/users/{id}/status")
    UserSummaryDto setUserStatus(@PathVariable("id") Long id, @RequestParam("active") boolean active);
}
